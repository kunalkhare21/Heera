package com.heera.issue.dto;

import java.time.Instant;

public record IssueResponse(
        Long id,
        Long projectId,
        String issueKey,
        String summary,
        String description,
        String issueType,
        String status,
        String priority,
        Long reporterId,
        Long assigneeId,
        Instant createdAt,
        Instant updatedAt
) {
}
