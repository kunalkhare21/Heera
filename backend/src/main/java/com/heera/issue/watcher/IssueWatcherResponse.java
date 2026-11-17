package com.heera.issue.watcher;

public record IssueWatcherResponse(
        Long userId,
        String fullName,
        String email,
        boolean watching
) {
}
