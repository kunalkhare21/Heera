package com.heera.issue.dto;

import jakarta.validation.constraints.NotNull;

public record ChangeIssueStatusRequest(

        @NotNull(message = "Issue status is required")
        IssueStatus status
) {
}
