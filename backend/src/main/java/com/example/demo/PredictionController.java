
package com.example.demo;

import jakarta.validation.Valid;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/matches")
public class PredictionController {

    private final PredictionService predictionService;
    private final LeaderboardService leaderboardService;

    public PredictionController(
            PredictionService predictionService,
            LeaderboardService leaderboardService) {
        this.predictionService = predictionService;
        this.leaderboardService = leaderboardService;
    }

    @PostMapping("/{id}/predictions")
    public PredictionResponse createPrediction(
            @PathVariable Long id,
            @Valid @RequestBody PredictionRequest request,
            Authentication authentication) {

        Prediction prediction = predictionService.createPrediction(
                id,
                authentication.getName(),
                request
        );

        return new PredictionResponse(prediction);
    }

    @GetMapping("/{id}/predictions")
    public List<MyPredictionResponse> getMyPredictions(
            @PathVariable Long id,
            Authentication authentication) {

        return predictionService.getMyPredictions(
                id,
                authentication.getName()
        );
    }

    @GetMapping("/{id}/leaderboard")
    public List<LeaderboardResponse> getLeaderboard(
            @PathVariable Long id) {

        return leaderboardService.getLeaderboard(id);
    }
}
