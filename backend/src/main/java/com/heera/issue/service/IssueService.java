
package com.heera.issue.service;

import com.heera.issue.Issue;
import com.heera.issue.IssueRepository;
import com.heera.issue.activity.IssueActivityService;
import com.heera.issue.dto.ChangeIssueStatusRequest;
import com.heera.issue.dto.CreateIssueRequest;
import com.heera.issue.dto.IssueResponse;
import com.heera.issue.dto.UpdateIssueRequest;
import com.heera.project.Project;
import com.heera.project.ProjectRepository;
import com.heera.sprint.SprintRepository;
import com.heera.sprint.SprintIssueHistory;
import com.heera.sprint.SprintIssueHistoryRepository;
import com.heera.user.UserRepository;
import com.heera.workspace.WorkspaceMembershipRepository;
import com.heera.workspace.WorkspaceRepository;
import com.heera.workspace.WorkspaceAdminPermission;
import com.heera.workspace.WorkspaceAdminPermissionRepository;
import com.heera.workspace.WorkspaceMembership;

import jakarta.persistence.EntityManager;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.util.List;
import java.util.Objects;

@Service
public class IssueService {

    private final IssueRepository issueRepository;
    private final ProjectRepository projectRepository;
    private final WorkspaceRepository workspaceRepository;
    private final WorkspaceMembershipRepository membershipRepository;
    private final WorkspaceAdminPermissionRepository permissionRepository;
    private final UserRepository userRepository;
    private final IssueActivityService activityService;
    private final EntityManager entityManager;
    private final SprintRepository sprintRepository;
    private final SprintIssueHistoryRepository sprintHistoryRepository;

    public IssueService(
            IssueRepository issueRepository,
            ProjectRepository projectRepository,
            WorkspaceRepository workspaceRepository,
            WorkspaceMembershipRepository membershipRepository,
            WorkspaceAdminPermissionRepository permissionRepository,
            UserRepository userRepository,
            IssueActivityService activityService,
            EntityManager entityManager,
            SprintRepository sprintRepository,
            SprintIssueHistoryRepository sprintHistoryRepository) {

        this.issueRepository = issueRepository;
        this.projectRepository = projectRepository;
        this.workspaceRepository = workspaceRepository;
        this.membershipRepository = membershipRepository;
        this.permissionRepository = permissionRepository;
        this.userRepository = userRepository;
        this.activityService = activityService;
        this.entityManager = entityManager;
        this.sprintRepository = sprintRepository;
        this.sprintHistoryRepository = sprintHistoryRepository;
    }

    @Transactional(readOnly = true)
    public List<IssueResponse> listIssues(
            Long workspaceId,
            Long projectId,
            Long userId) {

        requireWorkspaceMembership(workspaceId, userId);
        Project project = requireProject(workspaceId, projectId);

        return issueRepository
                .findAllByProjectIdOrderByIssueNumberAsc(projectId)
                .stream()
                .map(issue -> toResponse(issue, project))
                .toList();
    }

    @Transactional
    public IssueResponse createIssue(
            Long workspaceId,
            Long projectId,
            Long reporterId,
            CreateIssueRequest request) {

        requireWorkspaceMembership(workspaceId, reporterId);

        Project project = projectRepository
                .findByIdAndWorkspaceIdForUpdate(projectId, workspaceId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Project not found"));

        validateAssignee(workspaceId, request.assigneeId());

        validateAgileDetails(
                projectId,
                request.issueType().name(),
                request.epicId(),
                request.parentIssueId(),
                request.storyPoints(),
                null
        );

        Long nextIssueNumber =
                issueRepository.findMaxIssueNumberByProjectId(projectId) + 1;

        String description = normalizeDescription(request.description());
        String acceptanceCriteria =
                normalizeDescription(request.acceptanceCriteria());
        String backlogRank = normalizeBacklogRank(request.backlogRank());

        Issue issue = new Issue(
                project.getId(),
                nextIssueNumber,
                request.summary().trim(),
                description,
                request.issueType().name(),
                "OPEN",
                request.priority().name(),
                reporterId,
                request.assigneeId()
        );

        issue.updateAgileDetails(
                request.epicId(),
                request.parentIssueId(),
                request.storyPoints(),
                acceptanceCriteria,
                backlogRank
        );

        Issue savedIssue = issueRepository.save(issue);

        activityService.recordActivity(
                savedIssue.getId(),
                reporterId,
                "ISSUE_CREATED",
                null,
                null,
                project.getProjectKey() + "-" + savedIssue.getIssueNumber()
        );

        return toResponse(savedIssue, project);
    }

    @Transactional
    public IssueResponse updateIssue(
            Long workspaceId,
            Long projectId,
            Long issueId,
            Long userId,
            UpdateIssueRequest request) {

        requireWorkspaceMembership(workspaceId, userId);
        Project project = requireProject(workspaceId, projectId);
        Issue issue = requireIssue(projectId, issueId);

        validateAssignee(workspaceId, request.assigneeId());

        validateAgileDetails(
                projectId,
                request.issueType().name(),
                request.epicId(),
                request.parentIssueId(),
                request.storyPoints(),
                issueId
        );
        validateExistingChildren(issueId, request.issueType().name());

        String newSummary = request.summary().trim();
        String newDescription = normalizeDescription(request.description());
        String newIssueType = request.issueType().name();
        String newPriority = request.priority().name();
        Long newAssigneeId = request.assigneeId();

        Long newEpicId = request.epicId();
        Long newParentIssueId = request.parentIssueId();
        BigDecimal oldStoryPoints = issue.getStoryPoints();
        BigDecimal newStoryPoints = request.storyPoints();
        String newAcceptanceCriteria =
                normalizeDescription(request.acceptanceCriteria());
        String newBacklogRank = normalizeBacklogRank(request.backlogRank());

        boolean changed =
                !Objects.equals(issue.getSummary(), newSummary)
                || !Objects.equals(issue.getDescription(), newDescription)
                || !Objects.equals(issue.getIssueType(), newIssueType)
                || !Objects.equals(issue.getPriority(), newPriority)
                || !Objects.equals(issue.getAssigneeId(), newAssigneeId)
                || !Objects.equals(issue.getEpicId(), newEpicId)
                || !Objects.equals(issue.getParentIssueId(), newParentIssueId)
                || !Objects.equals(issue.getStoryPoints(), newStoryPoints)
                || !Objects.equals(issue.getAcceptanceCriteria(), newAcceptanceCriteria)
                || !Objects.equals(issue.getBacklogRank(), newBacklogRank);

        recordIfChanged(
                issue.getId(), userId, "summary",
                issue.getSummary(), newSummary);

        recordIfChanged(
                issue.getId(), userId, "description",
                issue.getDescription(), newDescription);

        recordIfChanged(
                issue.getId(), userId, "issueType",
                issue.getIssueType(), newIssueType);

        recordIfChanged(
                issue.getId(), userId, "priority",
                issue.getPriority(), newPriority);

        recordIfChanged(
                issue.getId(), userId, "assigneeId",
                issue.getAssigneeId(), newAssigneeId);

        recordIfChanged(
                issue.getId(), userId, "epicId",
                issue.getEpicId(), newEpicId);

        recordIfChanged(
                issue.getId(), userId, "parentIssueId",
                issue.getParentIssueId(), newParentIssueId);

        recordIfChanged(
                issue.getId(), userId, "storyPoints",
                issue.getStoryPoints(), newStoryPoints);

        recordIfChanged(
                issue.getId(), userId, "acceptanceCriteria",
                issue.getAcceptanceCriteria(), newAcceptanceCriteria);

        recordIfChanged(
                issue.getId(), userId, "backlogRank",
                issue.getBacklogRank(), newBacklogRank);
                

        issue.updateDetails(
                newSummary,
                newDescription,
                newIssueType,
                newPriority,
                newAssigneeId
        );

        issue.updateAgileDetails(
                newEpicId,
                newParentIssueId,
                newStoryPoints,
                newAcceptanceCriteria,
                newBacklogRank
        );

        if (changed) {
            issueRepository.saveAndFlush(issue);
            entityManager.refresh(issue);

            if (!Objects.equals(oldStoryPoints, newStoryPoints)) {
                recordSprintProgressEvent(issue, project, userId, "STORY_POINTS_CHANGED");
            }
        }

        return toResponse(issue, project);
    }

    @Transactional
    public IssueResponse changeIssueStatus(
            Long workspaceId,
            Long projectId,
            Long issueId,
            Long userId,
            ChangeIssueStatusRequest request) {

        requireWorkspaceMembership(workspaceId, userId);
        Project project = requireProject(workspaceId, projectId);
        Issue issue = requireIssue(projectId, issueId);

        String oldStatus = issue.getStatus();
        String newStatus = request.status().name();

        boolean changed = !Objects.equals(oldStatus, newStatus);

        if (changed) {
            activityService.recordActivity(
                    issue.getId(),
                    userId,
                    "ISSUE_STATUS_CHANGED",
                    "status",
                    oldStatus,
                    newStatus
            );

            issue.changeStatus(newStatus);

            issueRepository.saveAndFlush(issue);
            entityManager.refresh(issue);

            recordSprintProgressEvent(
                    issue, project, userId, "STATUS_CHANGED");
        }

        return toResponse(issue, project);
    }


        private void validateExistingChildren(
                Long issueId,
                String newIssueType) {

        boolean hasSubTasks =
                issueRepository.existsByParentIssueId(issueId);

        boolean hasEpicChildren =
                issueRepository.existsByEpicId(issueId);

        if (hasEpicChildren && !"EPIC".equals(newIssueType)) {
                throw new ResponseStatusException(
                        HttpStatus.BAD_REQUEST,
                        "This issue has Epic-linked issues and cannot be changed from EPIC type."
                );
        }

        if (hasSubTasks
                && !List.of("STORY", "TASK", "BUG").contains(newIssueType)) {
                throw new ResponseStatusException(
                        HttpStatus.BAD_REQUEST,
                        "This issue has Sub-tasks and must remain a Story, Task, or Bug."
                );
        }
        }

    private void validateAgileDetails(
            Long projectId,
            String issueType,
            Long epicId,
            Long parentIssueId,
            BigDecimal storyPoints,
            Long currentIssueId) {

        if ("EPIC".equals(issueType)) {
            if (epicId != null || parentIssueId != null) {
                throw new ResponseStatusException(
                        HttpStatus.BAD_REQUEST,
                        "An Epic cannot have another Epic or parent issue."
                );
            }
        }

        if ("SUB_TASK".equals(issueType)) {
            if (epicId != null) {
                throw new ResponseStatusException(
                        HttpStatus.BAD_REQUEST,
                        "A Sub-task cannot be directly assigned to an Epic. It inherits its Epic from its parent."
                );
            }

            if (parentIssueId == null) {
                throw new ResponseStatusException(
                        HttpStatus.BAD_REQUEST,
                        "A Sub-task must have a parent issue."
                );
            }
        } else if (parentIssueId != null) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Only Sub-tasks can have a parent issue."
            );
        }

        if (currentIssueId != null
                && currentIssueId.equals(parentIssueId)) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "An issue cannot be its own parent."
            );
        }

        if (epicId != null) {
            Issue epic = requireIssue(projectId, epicId);

            if (!"EPIC".equals(epic.getIssueType())) {
                throw new ResponseStatusException(
                        HttpStatus.BAD_REQUEST,
                        "The selected Epic must be an issue of type EPIC."
                );
            }

            if (currentIssueId != null
                    && currentIssueId.equals(epicId)) {
                throw new ResponseStatusException(
                        HttpStatus.BAD_REQUEST,
                        "An issue cannot be its own Epic."
                );
            }
        }

        if (parentIssueId != null) {
            Issue parent = requireIssue(projectId, parentIssueId);

            if (!List.of("STORY", "TASK", "BUG")
                    .contains(parent.getIssueType())) {
                throw new ResponseStatusException(
                        HttpStatus.BAD_REQUEST,
                        "A Sub-task parent must be a Story, Task, or Bug."
                );
            }
        }
    }

    private void recordIfChanged(
            Long issueId,
            Long actorId,
            String fieldName,
            Object oldValue,
            Object newValue) {

        if (Objects.equals(oldValue, newValue)) {
            return;
        }

        activityService.recordActivity(
                issueId,
                actorId,
                "ISSUE_FIELD_CHANGED",
                fieldName,
                oldValue == null ? null : oldValue.toString(),
                newValue == null ? null : newValue.toString()
        );
    }

    @Transactional
    public void deleteIssue(
            Long workspaceId,
            Long projectId,
            Long issueId,
            Long userId) {

        requireWorkspaceMembership(workspaceId, userId);
        requireProject(workspaceId, projectId);

        WorkspaceMembership membership = membershipRepository
                .findByWorkspaceIdAndUserId(workspaceId, userId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Workspace membership not found."
                ));

        String role = membership.getRole();

        if ("ADMIN".equalsIgnoreCase(role)) {

            boolean canDeleteIssues = permissionRepository
                    .findByWorkspaceId(workspaceId)
                    .map(WorkspaceAdminPermission::canDeleteIssues)
                    .orElse(false);

            if (!canDeleteIssues) {
                throw new ResponseStatusException(
                        HttpStatus.FORBIDDEN,
                        "You do not have permission to delete issues."
                );
            }

        } else if (!"OWNER".equalsIgnoreCase(role)) {

            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "You do not have permission to delete issues."
            );
        }

        Issue issue = requireIssue(projectId, issueId);

        issueRepository.delete(issue);
    }

    private void validateAssignee(Long workspaceId, Long assigneeId) {
        if (assigneeId != null
                && (!userRepository.existsById(assigneeId)
                || !membershipRepository.existsByWorkspaceIdAndUserId(
                        workspaceId, assigneeId))) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Assignee must be a member of this workspace");
        }
    }

    private String normalizeDescription(String description) {
        return description == null || description.isBlank()
                ? null
                : description.trim();
    }

    private String normalizeBacklogRank(String backlogRank) {
        return backlogRank == null || backlogRank.isBlank()
                ? null
                : backlogRank.trim();
    }

    private Issue requireIssue(Long projectId, Long issueId) {
        return issueRepository
                .findByIdAndProjectId(issueId, projectId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Issue not found"));
    }

    private void recordSprintProgressEvent(
            Issue issue,
            Project project,
            Long userId,
            String eventType) {

        Long sprintId = issue.getSprintId();

        if (sprintId == null
                || !sprintRepository.findByIdAndStatus(
                        sprintId, "ACTIVE").isPresent()) {
            return;
        }

        sprintHistoryRepository.save(
                new SprintIssueHistory(
                        sprintId,
                        issue,
                        project.getProjectKey(),
                        eventType,
                        userId
                )
        );
    }
    private IssueResponse toResponse(Issue issue, Project project) {
        return new IssueResponse(
                issue.getId(),
                issue.getProjectId(),
                project.getProjectKey() + "-" + issue.getIssueNumber(),
                issue.getSummary(),
                issue.getDescription(),
                issue.getIssueType(),
                issue.getStatus(),
                issue.getPriority(),
                issue.getReporterId(),
                issue.getAssigneeId(),
                issue.getCreatedAt(),
                issue.getUpdatedAt(),
                issue.getEpicId(),
                issue.getParentIssueId(),
                issue.getStoryPoints(),
                issue.getAcceptanceCriteria(),
                issue.getBacklogRank(),
                issue.getSprintId()
        );
    }

    private void requireWorkspaceMembership(Long workspaceId, Long userId) {
        if (!workspaceRepository.existsById(workspaceId)
                || !membershipRepository.existsByWorkspaceIdAndUserId(
                        workspaceId, userId)) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND, "Workspace not found");
        }
    }

    private Project requireProject(Long workspaceId, Long projectId) {
        return projectRepository
                .findByIdAndWorkspaceId(projectId, workspaceId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Project not found"));
    }
}




