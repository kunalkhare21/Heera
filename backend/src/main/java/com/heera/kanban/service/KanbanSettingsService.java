package com.heera.kanban.service;

import com.heera.kanban.ProjectKanbanSettings;
import com.heera.kanban.ProjectKanbanSettingsRepository;
import com.heera.kanban.ProjectKanbanUserPreference;
import com.heera.kanban.ProjectKanbanUserPreferenceRepository;
import com.heera.kanban.dto.KanbanSettingsResponse;
import com.heera.kanban.dto.UpdateKanbanPreferenceRequest;
import com.heera.kanban.dto.UpdateKanbanSettingsRequest;
import com.heera.project.Project;
import com.heera.project.ProjectRepository;
import com.heera.workspace.WorkspaceAdminPermission;
import com.heera.workspace.WorkspaceAdminPermissionRepository;
import com.heera.workspace.WorkspaceMembership;
import com.heera.workspace.WorkspaceMembershipRepository;
import com.heera.workspace.WorkspaceRepository;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.Locale;
import java.util.Set;

@Service
public class KanbanSettingsService {

    private static final Set<String> ALLOWED_SWIMLANE_MODES =
            Set.of("NONE", "ASSIGNEE", "PRIORITY", "EPIC");

    private final ProjectRepository projectRepository;
    private final WorkspaceRepository workspaceRepository;
    private final WorkspaceMembershipRepository membershipRepository;
    private final WorkspaceAdminPermissionRepository permissionRepository;
    private final ProjectKanbanSettingsRepository settingsRepository;
    private final ProjectKanbanUserPreferenceRepository preferenceRepository;

    public KanbanSettingsService(
            ProjectRepository projectRepository,
            WorkspaceRepository workspaceRepository,
            WorkspaceMembershipRepository membershipRepository,
            WorkspaceAdminPermissionRepository permissionRepository,
            ProjectKanbanSettingsRepository settingsRepository,
            ProjectKanbanUserPreferenceRepository preferenceRepository) {

        this.projectRepository = projectRepository;
        this.workspaceRepository = workspaceRepository;
        this.membershipRepository = membershipRepository;
        this.permissionRepository = permissionRepository;
        this.settingsRepository = settingsRepository;
        this.preferenceRepository = preferenceRepository;
    }

    @Transactional(readOnly = true)
    public KanbanSettingsResponse getSettings(
            Long workspaceId,
            Long projectId,
            Long userId) {

        requireProjectAccess(workspaceId, projectId, userId);

        ProjectKanbanSettings settings =
                settingsRepository.findById(projectId).orElse(null);

        ProjectKanbanUserPreference preference =
                preferenceRepository.findByProjectIdAndUserId(
                        projectId, userId).orElse(null);

        return new KanbanSettingsResponse(
                settings == null ? null : settings.getWipOpen(),
                settings == null ? null : settings.getWipInProgress(),
                settings == null ? null : settings.getWipInReview(),
                settings == null ? null : settings.getWipDone(),
                preference == null ? "NONE" : preference.getSwimlaneMode()
        );
    }

    @Transactional
    public KanbanSettingsResponse updateSettings(
            Long workspaceId,
            Long projectId,
            Long userId,
            UpdateKanbanSettingsRequest request) {

        WorkspaceMembership membership =
                requireProjectAccess(workspaceId, projectId, userId);

        requireSettingsPermission(workspaceId, membership);

        ProjectKanbanSettings settings =
                settingsRepository.findById(projectId)
                        .orElseGet(() -> new ProjectKanbanSettings(projectId));

        settings.updateLimits(
                request.wipOpen(),
                request.wipInProgress(),
                request.wipInReview(),
                request.wipDone()
        );

        settingsRepository.save(settings);

        return getSettings(workspaceId, projectId, userId);
    }

    @Transactional
    public KanbanSettingsResponse updatePreference(
            Long workspaceId,
            Long projectId,
            Long userId,
            UpdateKanbanPreferenceRequest request) {

        requireProjectAccess(workspaceId, projectId, userId);

        String swimlaneMode = request.swimlaneMode()
                .trim()
                .toUpperCase(Locale.ROOT);

        if (!ALLOWED_SWIMLANE_MODES.contains(swimlaneMode)) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Invalid swimlane mode"
            );
        }

        ProjectKanbanUserPreference preference =
                preferenceRepository.findByProjectIdAndUserId(
                        projectId, userId)
                        .orElseGet(() -> new ProjectKanbanUserPreference(
                                projectId, userId, swimlaneMode));

        preference.updateSwimlaneMode(swimlaneMode);
        preferenceRepository.save(preference);

        return getSettings(workspaceId, projectId, userId);
    }

    private WorkspaceMembership requireProjectAccess(
            Long workspaceId,
            Long projectId,
            Long userId) {

        if (!workspaceRepository.existsById(workspaceId)) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND, "Workspace not found");
        }

        WorkspaceMembership membership =
                membershipRepository.findByWorkspaceIdAndUserId(
                        workspaceId, userId)
                        .orElseThrow(() -> new ResponseStatusException(
                                HttpStatus.NOT_FOUND, "Workspace not found"));

        Project project = projectRepository.findByIdAndWorkspaceId(
                projectId, workspaceId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Project not found"));

        return membership;
    }

    private void requireSettingsPermission(
            Long workspaceId,
            WorkspaceMembership membership) {

        String role = membership.getRole()
                .toUpperCase(Locale.ROOT);

        if ("OWNER".equals(role)) {
            return;
        }

        if ("ADMIN".equals(role)) {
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
                "You do not have permission to update Kanban settings"
        );
    }
}