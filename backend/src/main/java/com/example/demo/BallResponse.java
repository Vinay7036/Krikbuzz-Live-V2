package com.example.demo;

public record BallResponse(
        Long id,
        Long matchId,
        Integer seq,
        Integer innings,
        Integer overNumber,
        Integer ballNumber,
        Integer runs,
        Boolean wicket,
        Boolean legalDelivery
) {
    public BallResponse(Ball ball) {
        this(
            ball.getId(),
            ball.getMatch().getId(),
            ball.getSeq(),
            ball.getInnings(),
            ball.getOverNumber(),
            ball.getBallNumber(),
            ball.getRuns(),
            ball.getWicket(),
            ball.getLegalDelivery()
        );
    }
}