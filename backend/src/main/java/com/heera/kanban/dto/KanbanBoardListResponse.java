package com.heera.kanban.dto;

import java.util.List;

public record KanbanBoardListResponse(
        List<KanbanBoardResponse> boards,
        Long selectedBoardId
) {
}
