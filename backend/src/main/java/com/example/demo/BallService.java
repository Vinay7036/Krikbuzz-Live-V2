package com.example.demo;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;

import java.util.List;

@Service
public class BallService {

    private final BallRepository ballRepository;
    private final MatchRepository matchRepository;
    private final MatchWebSocketHandler matchWebSocketHandler;
    private final PredictionScoringService predictionScoringService;
    private final CommentaryService commentaryService;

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

        Match match = matchRepository.findById(matchId)
                .orElseThrow(() -> new RuntimeException("Match not found"));

        List<Ball> existingBalls =
                ballRepository.findByMatchIdOrderBySeqAsc(matchId);

        int nextSeq = existingBalls.isEmpty()
                ? 1
                : existingBalls.get(existingBalls.size() - 1).getSeq() + 1;

        Ball lastInningsBall = null;

        for (Ball previousBall : existingBalls) {
            if (previousBall.getInnings().equals(request.getInnings())) {
                lastInningsBall = previousBall;
            }
        }

        int currentOver = 0;
        int currentBall = 1;

        if (lastInningsBall != null) {
            currentOver = lastInningsBall.getOverNumber();
            currentBall = lastInningsBall.getBallNumber();

            if (Boolean.TRUE.equals(lastInningsBall.getLegalDelivery())) {
                currentBall++;

                if (currentBall > 6) {
                    currentOver++;
                    currentBall = 1;
                }
            }
        }

        Ball ball = new Ball();

        ball.setMatch(match);
        ball.setSeq(nextSeq);
        ball.setInnings(request.getInnings());
        ball.setOverNumber(currentOver);
        ball.setBallNumber(currentBall);
        ball.setRuns(request.getRuns());
        ball.setWicket(Boolean.TRUE.equals(request.getWicket()));

        boolean legalDelivery =
                request.getLegalDelivery() == null
                        || request.getLegalDelivery();

        ball.setLegalDelivery(legalDelivery);

        Ball savedBall = ballRepository.save(ball);

        int completedOverNumber = currentOver;

        int legalBallsInOver = (int) ballRepository
                .findByMatchIdAndInningsOrderBySeqAsc(
                        matchId, request.getInnings())
                .stream()
                .filter(existing ->
                        existing.getOverNumber().equals(completedOverNumber)
                                && Boolean.TRUE.equals(existing.getLegalDelivery()))
                .count();

        if (legalDelivery && legalBallsInOver == 6) {
            predictionScoringService.scoreCompletedOver(
                    matchId,
                    request.getInnings(),
                    completedOverNumber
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