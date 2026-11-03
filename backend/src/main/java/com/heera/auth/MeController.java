package com.heera.auth;

import com.heera.user.User;

import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/auth")
public class MeController {

    @GetMapping("/me")
    public CurrentUserResponse getCurrentUser(
            @AuthenticationPrincipal User user) {

        return new CurrentUserResponse(
                user.getId(),
                user.getFullName(),
                user.getEmail()
        );
    }

    public record CurrentUserResponse(
            Long userId,
            String fullName,
            String email
    ) {}
}
