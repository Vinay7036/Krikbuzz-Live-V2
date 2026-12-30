package com.example.demo;

import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class PredictionScoringService {

    private final BallRepository ballRepository;
    private final PredictionRepository predictionRepository;

    public PredictionScoringService(
            BallRepository ballRepository,
            PredictionRepository predictionRepository) {

        this.ballRepository = ballRepository;
        this.predictionRepository = predictionRepository;
    }

    public void scoreCompletedOver(
            Long matchId,
            Integer innings,
            Integer overNumber) {

        List<Ball> balls =
                ballRepository.findByMatchIdAndInningsOrderBySeqAsc(
                        matchId, innings
                );

        int totalRuns = balls.stream()
                .filter(ball ->
                        ball.getOverNumber().equals(overNumber)
                )
                .mapToInt(Ball::getTotalRuns)
                .sum();

        String actualBucket;

        if (totalRuns <= 5) {
            actualBucket = "0-5";
        } else if (totalRuns <= 10) {
            actualBucket = "6-10";
        } else {
            actualBucket = "11+";
        }

        List<Prediction> predictions =
                predictionRepository.findByMatchIdAndInningsAndOverNumber(
                        matchId, innings, overNumber
                );

        for (Prediction prediction : predictions) {

            if (prediction.getBucket().equals(actualBucket)) {
                prediction.setPoints(10);
            } else if (areAdjacent(
                    prediction.getBucket(), actualBucket)) {
                prediction.setPoints(3);
            } else {
                prediction.setPoints(0);
            }
        }

        predictionRepository.saveAll(predictions);
    }

    private boolean areAdjacent(String predicted, String actual) {

        List<String> buckets = List.of("0-5", "6-10", "11+");

        return Math.abs(
                buckets.indexOf(predicted) - buckets.indexOf(actual)
        ) == 1;
    }
}