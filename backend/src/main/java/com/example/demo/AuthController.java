
package com.example.demo;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;

import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseCookie;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.time.Duration;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    private ResponseCookie createAuthCookie(
            String token,
            HttpServletRequest request,
            Duration maxAge) {

        boolean productionOrigin =
                "https://krikbuzz-live-v2-phi.vercel.app"
                        .equals(request.getHeader("Origin"));

        return ResponseCookie
                .from("KRIKBUZZ_TOKEN", token)
                .httpOnly(true)
                .secure(productionOrigin || request.isSecure())
                .path("/")
                .maxAge(maxAge)
                .sameSite(productionOrigin ? "None" : "Lax")
                .build();
    }

    @PostMapping("/signup")
    public ResponseEntity<AuthResponse> signup(
            @Valid @RequestBody SignupRequest request,
            HttpServletRequest httpRequest) {

        AuthResponse authResponse = authService.signup(request);

        ResponseCookie cookie = createAuthCookie(
                authResponse.getToken(),
                httpRequest,
                Duration.ofHours(24)
        );

        return ResponseEntity.status(HttpStatus.CREATED)
                .header(HttpHeaders.SET_COOKIE, cookie.toString())
                .body(authResponse);
    }

    @PostMapping("/login")
    public ResponseEntity<AuthResponse> login(
            @Valid @RequestBody LoginRequest request,
            HttpServletRequest httpRequest) {

        AuthResponse authResponse = authService.login(request);

        ResponseCookie cookie = createAuthCookie(
                authResponse.getToken(),
                httpRequest,
                Duration.ofHours(24)
        );

        return ResponseEntity.ok()
                .header(HttpHeaders.SET_COOKIE, cookie.toString())
                .body(authResponse);
    }

    @PostMapping("/logout")
    public ResponseEntity<Void> logout(HttpServletRequest httpRequest) {

        ResponseCookie cookie = createAuthCookie(
                "",
                httpRequest,
                Duration.ZERO
        );

        return ResponseEntity.noContent()
                .header(HttpHeaders.SET_COOKIE, cookie.toString())
                .build();
    }

    @GetMapping("/me")
    public ResponseEntity<AuthResponse.UserInfo> me(
            Authentication authentication) {

        if (authentication == null || !authentication.isAuthenticated()) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }

        String email = authentication.getName();

        AuthResponse.UserInfo userInfo =
                authService.getUserInfoByEmail(email);

        return ResponseEntity.ok(userInfo);
    }
}
