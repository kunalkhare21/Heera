
package com.heera.project.service;

import com.heera.project.Project;
import com.heera.project.ProjectRepository;
import com.heera.workspace.WorkspaceAdminPermission;
import com.heera.workspace.WorkspaceAdminPermissionRepository;
import com.heera.workspace.WorkspaceMembership;
import com.heera.workspace.WorkspaceMembershipRepository;
import com.heera.workspace.WorkspaceRepository;
import com.heera.issue.IssueRepository;
import com.heera.workflow.service.WorkflowService;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Locale;

@Service
public class ProjectService {

    private final ProjectRepository projectRepository;
    private final WorkspaceRepository workspaceRepository;
    private final WorkspaceMembershipRepository membershipRepository;
    private final WorkspaceAdminPermissionRepository permissionRepository;
    private final IssueRepository issueRepository;
    private final WorkflowService workflowService;

    public ProjectService(
            ProjectRepository projectRepository,
            WorkspaceRepository workspaceRepository,
            WorkspaceMembershipRepository membershipRepository,
            WorkspaceAdminPermissionRepository permissionRepository,
            IssueRepository issueRepository,
            WorkflowService workflowService) {

        this.projectRepository = projectRepository;
        this.workspaceRepository = workspaceRepository;
        this.membershipRepository = membershipRepository;
        this.permissionRepository = permissionRepository;
        this.issueRepository = issueRepository;
        this.workflowService = workflowService;
    }

    @Transactional(readOnly = true)
    public List<Project> listProjects(Long workspaceId, Long userId) {
        requireWorkspaceMembership(workspaceId, userId);

        return projectRepository
                .findAllByWorkspaceIdOrderByCreatedAtDesc(workspaceId);
    }

    @Transactional
    public Project createProject(
            Long workspaceId,
            Long userId,
            String name,
            String projectKey,
            String description) {

        WorkspaceMembership membership =
                requireWorkspaceMembership(workspaceId, userId);

        requireProjectCreationPermission(workspaceId, membership);

        String normalizedName = validateName(name);
        String normalizedKey = validateProjectKey(projectKey);

        validateDescription(description);

        if (projectRepository.existsByWorkspaceIdAndProjectKey(
                workspaceId, normalizedKey)) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "A project with this key already exists in the workspace");
        }

        String normalizedDescription = normalizeDescription(description);

        Project project = new Project(
                workspaceId,
                normalizedName,
                normalizedKey,
                normalizedDescription,
                userId
        );

        Project savedProject = projectRepository.save(project);
        workflowService.createDefaultWorkflow(savedProject.getId());

        return savedProject;
    }

    @Transactional
    public Project updateProject(
            Long workspaceId,
            Long projectId,
            Long userId,
            String name,
            String projectKey,
            String description) {

        WorkspaceMembership membership =
                requireWorkspaceMembership(workspaceId, userId);

        requireProjectSettingsPermission(workspaceId, membership);

        Project project = projectRepository
                .findByIdAndWorkspaceIdForUpdate(projectId, workspaceId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Project not found"));

        String normalizedName = validateName(name);
        String normalizedKey = validateProjectKey(projectKey);

        validateDescription(description);

        if (!project.getProjectKey().equals(normalizedKey)
                && projectRepository.existsByWorkspaceIdAndProjectKey(
                        workspaceId, normalizedKey)) {

            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "A project with this key already exists in the workspace");
        }

        String normalizedDescription = normalizeDescription(description);

        project.updateDetails(
                normalizedName,
                normalizedKey,
                normalizedDescription
        );

        return projectRepository.save(project);
    }

    @Transactional
        public void deleteProject(
                Long workspaceId,
                Long projectId,
                Long userId) {

        WorkspaceMembership membership =
                requireWorkspaceMembership(workspaceId, userId);

        requireProjectDeletionPermission(workspaceId, membership);

        Project project = projectRepository
                .findByIdAndWorkspaceIdForUpdate(projectId, workspaceId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Project not found"));

        // Delete associated issues before deleting the project.
        issueRepository.deleteAllByProjectId(project.getId());

        projectRepository.delete(project);
        }

    private void requireProjectCreationPermission(
            Long workspaceId,
            WorkspaceMembership membership) {

        String role = membership.getRole();

        if ("OWNER".equalsIgnoreCase(role)) {
            return;
        }

        if ("ADMIN".equalsIgnoreCase(role)) {
            WorkspaceAdminPermission permissions =
                    permissionRepository.findByWorkspaceId(workspaceId)
                            .orElse(null);

            if (permissions != null && permissions.canCreateProjects()) {
                return;
            }
        }

        throw new ResponseStatusException(
                HttpStatus.FORBIDDEN,
                "You do not have permission to create projects");
    }

    private void requireProjectSettingsPermission(
            Long workspaceId,
            WorkspaceMembership membership) {

        String role = membership.getRole();

        if ("OWNER".equalsIgnoreCase(role)) {
            return;
        }

        if ("ADMIN".equalsIgnoreCase(role)) {
            WorkspaceAdminPermission permissions =
                    permissionRepository.findByWorkspaceId(workspaceId)
                            .orElse(null);

            if (permissions != null
                    && permissions.canManageProjectSettings()) {
                return;
            }
        }

        throw new ResponseStatusException(
                HttpStatus.FORBIDDEN,
                "You do not have permission to update project settings");
    }

    private void requireProjectDeletionPermission(
                Long workspaceId,
                WorkspaceMembership membership) {

        String role = membership.getRole();

        if ("OWNER".equalsIgnoreCase(role)) {
                return;
        }

        if ("ADMIN".equalsIgnoreCase(role)) {
                WorkspaceAdminPermission permissions =
                        permissionRepository.findByWorkspaceId(workspaceId)
                                .orElse(null);

                if (permissions != null && permissions.canDeleteProjects()) {
                return;
                }
        }

        throw new ResponseStatusException(
                HttpStatus.FORBIDDEN,
                "You do not have permission to delete projects");
        }

    private String validateName(String name) {

        if (name == null || name.isBlank()) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Project name is required");
        }

        String normalizedName = name.trim();

        if (normalizedName.length() > 120) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Project name must not exceed 120 characters");
        }

        return normalizedName;
    }

    private String validateProjectKey(String projectKey) {

        if (projectKey == null || projectKey.isBlank()) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Project key is required");
        }

        String normalizedKey =
                projectKey.trim().toUpperCase(Locale.ROOT);

        if (!normalizedKey.matches("[A-Z][A-Z0-9]{1,19}")) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Project key must be 2-20 characters, start with a letter, "
                            + "and contain only letters and numbers");
        }

        return normalizedKey;
    }

    private void validateDescription(String description) {

        if (description != null && description.length() > 5000) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Project description must not exceed 5000 characters");
        }
    }

    private String normalizeDescription(String description) {

        return description == null || description.isBlank()
                ? null
                : description.trim();
    }

    private WorkspaceMembership requireWorkspaceMembership(
            Long workspaceId,
            Long userId) {

        if (!workspaceRepository.existsById(workspaceId)) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "Workspace not found");
        }

        return membershipRepository.findByWorkspaceIdAndUserId(
                        workspaceId, userId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Workspace not found"));
    }
}
