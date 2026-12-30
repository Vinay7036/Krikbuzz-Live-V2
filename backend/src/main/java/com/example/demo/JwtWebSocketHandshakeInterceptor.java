package com.example.demo;

import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;

import org.springframework.http.server.ServerHttpRequest;
import org.springframework.http.server.ServerHttpResponse;
import org.springframework.http.server.ServletServerHttpRequest;
import org.springframework.stereotype.Component;
import org.springframework.web.socket.WebSocketHandler;
import org.springframework.web.socket.server.HandshakeInterceptor;

import java.util.Map;
import java.util.Set;

@Component
public class JwtWebSocketHandshakeInterceptor implements HandshakeInterceptor {

    private final JwtService jwtService;
    private final UserRepository userRepository;

    private static final Set<String> ALLOWED_ROLES =
            Set.of("ADMIN", "FAN");

    public JwtWebSocketHandshakeInterceptor(
            JwtService jwtService,
            UserRepository userRepository) {
        this.jwtService = jwtService;
        this.userRepository = userRepository;
    }

    @Override
    public boolean beforeHandshake(
            ServerHttpRequest request,
            ServerHttpResponse response,
            WebSocketHandler wsHandler,
            Map<String, Object> attributes) {

        if (!(request instanceof ServletServerHttpRequest servletRequest)) {
            return false;
        }

        HttpServletRequest httpRequest =
                servletRequest.getServletRequest();

        Cookie[] cookies = httpRequest.getCookies();

        if (cookies == null) {
            return false;
        }

        for (Cookie cookie : cookies) {

            if ("KRIKBUZZ_TOKEN".equals(cookie.getName())) {

                String token = cookie.getValue();

                if (token == null || token.isBlank()
                        || !jwtService.isTokenValid(token)) {
                    return false;
                }

                String email = jwtService.extractEmail(token);

                var userOptional = userRepository.findByEmail(email);

                if (userOptional.isEmpty()) {
                    return false;
                }

                AppUser user = userOptional.get();
                String currentRole = user.getRole();

                if (!ALLOWED_ROLES.contains(currentRole)) {
                    return false;
                }

                attributes.put("userEmail", user.getEmail());
                attributes.put("userRole", currentRole);

                return true;
            }
        }

        return false;
    }

    @Override
    public void afterHandshake(
            ServerHttpRequest request,
            ServerHttpResponse response,
            WebSocketHandler wsHandler,
            Exception exception) {
    }
}