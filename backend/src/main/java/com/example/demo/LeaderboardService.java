
package com.example.demo;

import org.springframework.stereotype.Service;

import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class LeaderboardService {

    private final PredictionRepository predictionRepository;

    public LeaderboardService(PredictionRepository predictionRepository) {
        this.predictionRepository = predictionRepository;
    }

    public List<LeaderboardResponse> getLeaderboard(Long matchId) {

        Map<Long, Integer> totalPoints = predictionRepository
                .findByMatchId(matchId)
                .stream()
                .collect(Collectors.groupingBy(
                        prediction -> prediction.getUser().getId(),
                        Collectors.summingInt(Prediction::getPoints)
                ));

        return totalPoints.entrySet()
                .stream()
                .map(entry -> {
                    Prediction prediction = predictionRepository
                            .findByMatchId(matchId)
                            .stream()
                            .filter(p -> p.getUser().getId()
                                    .equals(entry.getKey()))
                            .findFirst()
                            .orElseThrow();

                    return new LeaderboardResponse(
                            entry.getKey(),
                            prediction.getUser().getName(),
                            entry.getValue()
                    );
                })
                .sorted(Comparator.comparing(
                        LeaderboardResponse::points).reversed())
                .toList();
    }
}
