package com.heera.issue.dto;

import com.heera.issue.dto.CreateIssueRequest.IssuePriority;
import com.heera.issue.dto.CreateIssueRequest.IssueType;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record UpdateIssueRequest(

        @NotBlank(message = "Issue summary is required")
        @Size(max = 255, message = "Issue summary must not exceed 255 characters")
        String summary,

        @Size(max = 10000, message = "Description must not exceed 10000 characters")
        String description,

        @NotNull(message = "Issue type is required")
        IssueType issueType,

        @NotNull(message = "Priority is required")
        IssuePriority priority,

        Long assigneeId
) {
}
