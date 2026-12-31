
package com.example.demo;

import org.springframework.context.annotation.Configuration;
import org.springframework.web.socket.config.annotation.EnableWebSocket;
import org.springframework.web.socket.config.annotation.WebSocketConfigurer;
import org.springframework.web.socket.config.annotation.WebSocketHandlerRegistry;

@Configuration
@EnableWebSocket
public class WebSocketConfig implements WebSocketConfigurer {

    private final MatchWebSocketHandler matchWebSocketHandler;
    private final JwtWebSocketHandshakeInterceptor handshakeInterceptor;

    public WebSocketConfig(
            MatchWebSocketHandler matchWebSocketHandler,
            JwtWebSocketHandshakeInterceptor handshakeInterceptor) {
        this.matchWebSocketHandler = matchWebSocketHandler;
        this.handshakeInterceptor = handshakeInterceptor;
    }

    @Override
    public void registerWebSocketHandlers(WebSocketHandlerRegistry registry) {
        registry.addHandler(matchWebSocketHandler, "/ws")
                .addInterceptors(handshakeInterceptor)
                .setAllowedOrigins(
        "http://localhost:5173",
        "https://krikbuzz-live-v2-phi.vercel.app"
);
    }
}
