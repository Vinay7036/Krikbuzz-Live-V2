package com.example.demo;

import org.springframework.stereotype.Service;
import java.util.List;

@Service
public class ScoreboardService {

    private final BallRepository ballRepository;

    public ScoreboardService(BallRepository ballRepository) {
        this.ballRepository = ballRepository;
    }

    public ScoreboardResponse getScoreboard(Long matchId, Integer innings) {

        List<Ball> balls =
                ballRepository.findByMatchIdAndInningsOrderBySeqAsc(
                        matchId, innings
                );

        int runs = 0;
        int wickets = 0;
        int legalBalls = 0;

        for (Ball ball : balls) {

            // Batter runs + extras
            runs += ball.getTotalRuns();

            if (Boolean.TRUE.equals(ball.getWicket())) {
                wickets++;
            }

            if (Boolean.TRUE.equals(ball.getLegalDelivery())) {
                legalBalls++;
            }
        }

        String overs = (legalBalls / 6) + "." + (legalBalls % 6);

        return new ScoreboardResponse(
                innings,
                runs,
                wickets,
                legalBalls,
                overs
        );
    }
}