package com.example.demo;

import java.time.LocalDateTime;

public record ChatResponse(
        Long id,
        Long userId,
        String userName,
        String text,
        LocalDateTime createdAt
) {
    public ChatResponse(ChatMessage message) {
        this(
                message.getId(),
                message.getUser().getId(),
                message.getUser().getName(),
                message.getText(),
                message.getCreatedAt()
        );
    }
}