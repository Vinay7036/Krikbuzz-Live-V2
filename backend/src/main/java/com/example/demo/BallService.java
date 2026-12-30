
package com.example.demo;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;

import java.util.List;
import java.util.Locale;
import java.util.Set;

@Service
public class BallService {

    private final BallRepository ballRepository;
    private final MatchRepository matchRepository;
    private final MatchWebSocketHandler matchWebSocketHandler;
    private final PredictionScoringService predictionScoringService;
    private final CommentaryService commentaryService;

    private static final Set<String> ALLOWED_TYPES = Set.of(
            "NORMAL", "WIDE", "NO_BALL", "BYE", "LEG_BYE"
    );

    public BallService(
            BallRepository ballRepository,
            MatchRepository matchRepository,
            MatchWebSocketHandler matchWebSocketHandler,
            PredictionScoringService predictionScoringService,
            CommentaryService commentaryService) {

        this.ballRepository = ballRepository;
        this.matchRepository = matchRepository;
        this.matchWebSocketHandler = matchWebSocketHandler;
        this.predictionScoringService = predictionScoringService;
        this.commentaryService = commentaryService;
    }

    @Transactional
    public Ball recordBall(Long matchId, BallRequest request) {

        if (request == null) {
            throw new IllegalArgumentException("Delivery details are required");
        }

        if (request.getInnings() == null
                || request.getInnings() < 1
                || request.getInnings() > 2) {
            throw new IllegalArgumentException(
                    "Innings must be either 1 or 2"
            );
        }

        if (request.getRuns() == null
                || request.getRuns() < 0
                || request.getRuns() > 6) {
            throw new IllegalArgumentException(
                    "Batter runs must be between 0 and 6"
            );
        }

        if (request.getExtraRuns() == null
                || request.getExtraRuns() < 0
                || request.getExtraRuns() > 100) {
            throw new IllegalArgumentException(
                    "Extra runs must be between 0 and 100"
            );
        }

        if (request.getExtraType() == null
                || request.getExtraType().isBlank()) {
            throw new IllegalArgumentException(
                    "Delivery type is required"
            );
        }

        String extraType = request.getExtraType()
                .trim()
                .toUpperCase(Locale.ROOT);

        if (!ALLOWED_TYPES.contains(extraType)) {
            throw new IllegalArgumentException("Invalid delivery type");
        }

        int runs = request.getRuns();
        int extraRuns = request.getExtraRuns();

        if (extraType.equals("NORMAL") && extraRuns != 0) {
            throw new IllegalArgumentException(
                    "Normal delivery cannot have extra runs"
            );
        }

        if ((extraType.equals("WIDE")
                || extraType.equals("BYE")
                || extraType.equals("LEG_BYE"))
                && runs != 0) {
            throw new IllegalArgumentException(
                    "Batter runs must be zero for this delivery type"
            );
        }

        if (extraType.equals("WIDE") && extraRuns < 1) {
            throw new IllegalArgumentException(
                    "A wide must include its penalty run"
            );
        }

        if ((extraType.equals("NO_BALL")
                || extraType.equals("BYE")
                || extraType.equals("LEG_BYE"))
                && extraRuns < 1) {
            throw new IllegalArgumentException(
                    "This delivery type must have at least one extra run"
            );
        }

       Match match = matchRepository.findById(matchId)
        .orElseThrow(() -> new RuntimeException("Match not found"));

if (!"LIVE".equalsIgnoreCase(match.getStatus())) {
    throw new IllegalStateException(
            "Scoring is allowed only for LIVE matches"
    );
}
        List<Ball> existingBalls =
                ballRepository.findByMatchIdOrderBySeqAsc(matchId);

        int nextSeq = existingBalls.isEmpty()
                ? 1
                : existingBalls.get(existingBalls.size() - 1).getSeq() + 1;

        List<Ball> inningsBalls =
                ballRepository.findByMatchIdAndInningsOrderBySeqAsc(
                        matchId, request.getInnings()
                );

        // Only legal deliveries count towards the over.
        int legalBalls = (int) inningsBalls.stream()
                .filter(ball -> Boolean.TRUE.equals(ball.getLegalDelivery()))
                .count();

        int currentOver = legalBalls / 6;
        int currentBall = (legalBalls % 6) + 1;

        boolean legalDelivery =
                !extraType.equals("WIDE")
                && !extraType.equals("NO_BALL");

        Ball ball = new Ball();

        ball.setMatch(match);
        ball.setSeq(nextSeq);
        ball.setInnings(request.getInnings());
        ball.setOverNumber(currentOver);
        ball.setBallNumber(currentBall);
        ball.setRuns(runs);
        ball.setExtraType(extraType);
        ball.setExtraRuns(extraRuns);
        ball.setWicket(Boolean.TRUE.equals(request.getWicket()));
        ball.setLegalDelivery(legalDelivery);

        Ball savedBall = ballRepository.save(ball);

        int legalBallsInOver = (int) ballRepository
                .findByMatchIdAndInningsOrderBySeqAsc(
                        matchId, request.getInnings()
                )
                .stream()
                .filter(existing ->
                        existing.getOverNumber().equals(currentOver)
                        && Boolean.TRUE.equals(existing.getLegalDelivery())
                )
                .count();

        if (legalDelivery && legalBallsInOver == 6) {
            predictionScoringService.scoreCompletedOver(
                    matchId,
                    request.getInnings(),
                    currentOver
            );
        }

        TransactionSynchronizationManager.registerSynchronization(
                new TransactionSynchronization() {
                    @Override
                    public void afterCommit() {
                        matchWebSocketHandler.broadcastBall(savedBall);
                        commentaryService.generateCommentary(savedBall);
                    }
                }
        );

        return savedBall;
    }
}
