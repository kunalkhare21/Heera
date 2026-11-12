package com.heera.kanban;

import org.springframework.data.jpa.repository.JpaRepository;

public interface ProjectKanbanSettingsRepository
        extends JpaRepository<ProjectKanbanSettings, Long> {
}