package com.heera.workspace;

public record WorkspaceMemberResponse(
        Long userId,
        String fullName,
        String email,
        String role
) {
}
