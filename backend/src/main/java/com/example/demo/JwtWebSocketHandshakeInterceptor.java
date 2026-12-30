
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

@Component
public class JwtWebSocketHandshakeInterceptor implements HandshakeInterceptor {

    private final JwtService jwtService;

    public JwtWebSocketHandshakeInterceptor(JwtService jwtService) {
        this.jwtService = jwtService;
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

                if (token != null && !token.isBlank()
                        && jwtService.isTokenValid(token)) {

                    attributes.put(
                            "userEmail",
                            jwtService.extractEmail(token)
                    );

                    attributes.put(
                            "userRole",
                            jwtService.extractRole(token)
                    );

                    return true;
                }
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
