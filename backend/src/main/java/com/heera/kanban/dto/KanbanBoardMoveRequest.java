package com.heera.kanban.dto;

import jakarta.validation.constraints.NotNull;

public record KanbanBoardMoveRequest(
        @NotNull Long statusId
) {
}
