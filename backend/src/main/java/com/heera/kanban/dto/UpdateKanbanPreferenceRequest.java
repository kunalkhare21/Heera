package com.heera.kanban.dto;

import jakarta.validation.constraints.NotBlank;

public record UpdateKanbanPreferenceRequest(

        @NotBlank(message = "Swimlane mode is required")
        String swimlaneMode

) {
}