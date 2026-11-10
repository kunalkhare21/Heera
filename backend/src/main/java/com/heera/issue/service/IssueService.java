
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

    public IssueService(
            IssueRepository issueRepository,
            ProjectRepository projectRepository,
            WorkspaceRepository workspaceRepository,
            WorkspaceMembershipRepository membershipRepository,
            WorkspaceAdminPermissionRepository permissionRepository,
            UserRepository userRepository,
            IssueActivityService activityService,
            EntityManager entityManager) {

        this.issueRepository = issueRepository;
        this.projectRepository = projectRepository;
        this.workspaceRepository = workspaceRepository;
        this.membershipRepository = membershipRepository;
        this.permissionRepository = permissionRepository;
        this.userRepository = userRepository;
        this.activityService = activityService;
        this.entityManager = entityManager;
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

        Long nextIssueNumber =
                issueRepository.findMaxIssueNumberByProjectId(projectId) + 1;

        String description = normalizeDescription(request.description());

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

        String newSummary = request.summary().trim();
        String newDescription = normalizeDescription(request.description());
        String newIssueType = request.issueType().name();
        String newPriority = request.priority().name();
        Long newAssigneeId = request.assigneeId();

        boolean changed =
                !Objects.equals(issue.getSummary(), newSummary)
                || !Objects.equals(issue.getDescription(), newDescription)
                || !Objects.equals(issue.getIssueType(), newIssueType)
                || !Objects.equals(issue.getPriority(), newPriority)
                || !Objects.equals(issue.getAssigneeId(), newAssigneeId);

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

        issue.updateDetails(
                newSummary,
                newDescription,
                newIssueType,
                newPriority,
                newAssigneeId
        );

        if (changed) {
            issueRepository.saveAndFlush(issue);
            entityManager.refresh(issue);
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
        }

        return toResponse(issue, project);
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

    private Issue requireIssue(Long projectId, Long issueId) {
        return issueRepository
                .findByIdAndProjectId(issueId, projectId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Issue not found"));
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
                issue.getUpdatedAt()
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
