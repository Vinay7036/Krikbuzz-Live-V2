package com.example.demo;

public record MyPredictionResponse(
        Long id,
        Integer innings,
        Integer overNumber,
        String bucket,
        Integer points
) {
    public MyPredictionResponse(Prediction prediction) {
        this(
                prediction.getId(),
                prediction.getInnings(),
                prediction.getOverNumber(),
                prediction.getBucket(),
                prediction.getPoints()
        );
    }
}