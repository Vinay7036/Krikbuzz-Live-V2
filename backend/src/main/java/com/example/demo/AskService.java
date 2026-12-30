
package com.example.demo;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.Locale;

@Service
public class AskService {

    private final MatchRepository matchRepository;
    private final ScoreboardService scoreboardService;

    public AskService(
            MatchRepository matchRepository,
            ScoreboardService scoreboardService) {
        this.matchRepository = matchRepository;
        this.scoreboardService = scoreboardService;
    }

    public AskResponse answerQuestion(Long matchId, AskRequest request) {

        matchRepository.findById(matchId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Match not found"));

        String question = request.getQuestion()
                .toLowerCase(Locale.ROOT);

        ScoreboardResponse scoreboard =
                scoreboardService.getScoreboard(matchId, 1);

        if (question.contains("legal ball")
                || question.contains("legal delivery")) {

            return new AskResponse(String.format(
                    "Innings %d has %d legal balls bowled.",
                    scoreboard.innings(),
                    scoreboard.legalBalls()
            ));
        }

        if (question.contains("score")
                || question.contains("runs")
                || question.contains("wickets")
                || question.contains("overs")) {

            String answer = String.format(
                    "Innings 1: %d runs, %d wickets in %s overs.",
                    scoreboard.runs(),
                    scoreboard.wickets(),
                    scoreboard.overs()
            );

            return new AskResponse(answer);
        }

        return new AskResponse(
                "I don't have enough stored match data to answer that question."
        );
    }
}
