package com.example.demo;

public record BallResponse(
        Long id,
        Long matchId,
        Integer seq,
        Integer innings,
        Integer overNumber,
        Integer ballNumber,
        Integer runs,
        String extraType,
        Integer extraRuns,
        Integer totalRuns,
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
                ball.getExtraType(),
                ball.getExtraRuns(),
                ball.getTotalRuns(),
                ball.getWicket(),
                ball.getLegalDelivery()
        );
    }
}