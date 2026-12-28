
package com.example.demo;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class PredictionService {

    private final PredictionRepository predictionRepository;
    private final MatchRepository matchRepository;
    private final UserRepository userRepository;
    private final BallRepository ballRepository;

    public PredictionService(
            PredictionRepository predictionRepository,
            MatchRepository matchRepository,
            UserRepository userRepository,
            BallRepository ballRepository) {
        this.predictionRepository = predictionRepository;
        this.matchRepository = matchRepository;
        this.userRepository = userRepository;
        this.ballRepository = ballRepository;
    }

    @Transactional
    public Prediction createPrediction(
            Long matchId,
            String email,
            PredictionRequest request) {

        if (!List.of("0-5", "6-10", "11+")
                .contains(request.getBucket())) {
            throw new RuntimeException("Invalid prediction bucket");
        }

        Match match = matchRepository.findById(matchId)
                .orElseThrow(() -> new RuntimeException("Match not found"));

        AppUser user = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));

        List<Ball> balls = ballRepository
                .findByMatchIdAndInningsOrderBySeqAsc(
                        matchId, request.getInnings());

        boolean overStarted = balls.stream()
                .anyMatch(ball -> ball.getOverNumber()
                        .equals(request.getOver()));

        if (overStarted) {
            throw new RuntimeException(
                    "Predictions are locked because this over has started");
        }

        boolean alreadyPredicted = predictionRepository
                .findByMatchIdAndUserIdAndInningsAndOverNumber(
                        matchId,
                        user.getId(),
                        request.getInnings(),
                        request.getOver())
                .isPresent();

        if (alreadyPredicted) {
            throw new RuntimeException(
                    "You have already predicted for this over");
        }

        Prediction prediction = new Prediction();
        prediction.setMatch(match);
        prediction.setUser(user);
        prediction.setInnings(request.getInnings());
        prediction.setOverNumber(request.getOver());
        prediction.setBucket(request.getBucket());

        return predictionRepository.save(prediction);
    }

    @Transactional(readOnly = true)
    public List<MyPredictionResponse> getMyPredictions(
            Long matchId,
            String email) {

        AppUser user = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));

        matchRepository.findById(matchId)
                .orElseThrow(() -> new RuntimeException("Match not found"));

        return predictionRepository
                .findByMatchIdAndUserId(matchId, user.getId())
                .stream()
                .map(MyPredictionResponse::new)
                .toList();
    }
}
