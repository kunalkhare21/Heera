package com.heera.workspace;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface WorkspaceAdminPermissionRepository
        extends JpaRepository<WorkspaceAdminPermission, Long> {

    Optional<WorkspaceAdminPermission> findByWorkspaceId(Long workspaceId);
}
