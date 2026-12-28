package com.example.demo;

public record PredictionResponse(
        Long id,
        Long matchId,
        Long userId,
        Integer innings,
        Integer over,
        String bucket,
        Integer points
) {
    public PredictionResponse(Prediction prediction) {
        this(
                prediction.getId(),
                prediction.getMatch().getId(),
                prediction.getUser().getId(),
                prediction.getInnings(),
                prediction.getOverNumber(),
                prediction.getBucket(),
                prediction.getPoints()
        );
    }
}