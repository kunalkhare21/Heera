
package com.heera.auth;

import com.heera.auth.dto.LoginRequest;
import com.heera.auth.dto.RegisterRequest;
import com.heera.auth.service.LoginService;
import com.heera.auth.service.LoginService.InvalidCredentialsException;
import com.heera.auth.service.RegistrationService;
import com.heera.auth.service.RegistrationService.EmailAlreadyRegisteredException;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final RegistrationService registrationService;
    private final LoginService loginService;

    public AuthController(
            RegistrationService registrationService,
            LoginService loginService) {
        this.registrationService = registrationService;
        this.loginService = loginService;
    }

    @PostMapping("/register")
    public ResponseEntity<RegistrationService.RegistrationResult> register(
            @Valid @RequestBody RegisterRequest request) {

        RegistrationService.RegistrationResult result =
                registrationService.register(request);

        return ResponseEntity.status(HttpStatus.CREATED).body(result);
    }

    @PostMapping("/login")
    public ResponseEntity<LoginService.LoginResult> login(
            @Valid @RequestBody LoginRequest request) {

        LoginService.LoginResult result = loginService.login(request);

        return ResponseEntity.ok(result);
    }

    @RestControllerAdvice
    public static class AuthExceptionHandler {

        public record ErrorResponse(String message) {
        }

        @ExceptionHandler(EmailAlreadyRegisteredException.class)
        public ResponseEntity<ErrorResponse> handleDuplicateEmail(
                EmailAlreadyRegisteredException exception) {

            return ResponseEntity.status(HttpStatus.CONFLICT)
                    .body(new ErrorResponse(exception.getMessage()));
        }

        @ExceptionHandler(InvalidCredentialsException.class)
        public ResponseEntity<ErrorResponse> handleInvalidCredentials(
                InvalidCredentialsException exception) {

            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(new ErrorResponse(exception.getMessage()));
        }
    }
}
