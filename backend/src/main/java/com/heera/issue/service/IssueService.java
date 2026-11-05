package com.heera.issue.service;

import com.heera.issue.Issue;
import com.heera.issue.IssueRepository;
import com.heera.issue.dto.ChangeIssueStatusRequest;
import com.heera.issue.dto.CreateIssueRequest;
import com.heera.issue.dto.IssueResponse;
import com.heera.issue.dto.UpdateIssueRequest;
import com.heera.project.Project;
import com.heera.project.ProjectRepository;
import com.heera.user.UserRepository;
import com.heera.workspace.WorkspaceMembershipRepository;
import com.heera.workspace.WorkspaceRepository;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
public class IssueService {

    private final IssueRepository issueRepository;
    private final ProjectRepository projectRepository;
    private final WorkspaceRepository workspaceRepository;
    private final WorkspaceMembershipRepository membershipRepository;
    private final UserRepository userRepository;

    public IssueService(
            IssueRepository issueRepository,
            ProjectRepository projectRepository,
            WorkspaceRepository workspaceRepository,
            WorkspaceMembershipRepository membershipRepository,
            UserRepository userRepository) {
        this.issueRepository = issueRepository;
        this.projectRepository = projectRepository;
        this.workspaceRepository = workspaceRepository;
        this.membershipRepository = membershipRepository;
        this.userRepository = userRepository;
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

        issue.updateDetails(
                request.summary().trim(),
                normalizeDescription(request.description()),
                request.issueType().name(),
                request.priority().name(),
                request.assigneeId()
        );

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

        issue.changeStatus(request.status().name());

        return toResponse(issue, project);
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
