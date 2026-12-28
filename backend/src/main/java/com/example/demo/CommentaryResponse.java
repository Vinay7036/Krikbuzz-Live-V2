package com.example.demo;

import java.time.LocalDateTime;

public record CommentaryResponse(
        Long id,
        Integer innings,
        Integer overNumber,
        Integer ballNumber,
        String text,
        LocalDateTime createdAt
) {
    public CommentaryResponse(Commentary commentary) {
        this(
                commentary.getId(),
                commentary.getBall().getInnings(),
                commentary.getBall().getOverNumber(),
                commentary.getBall().getBallNumber(),
                commentary.getText(),
                commentary.getCreatedAt()
        );
    }
}