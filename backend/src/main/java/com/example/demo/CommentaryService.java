package com.example.demo;

import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class CommentaryService {

    private final CommentaryRepository commentaryRepository;
    private final MatchRepository matchRepository;

    public CommentaryService(
            CommentaryRepository commentaryRepository,
            MatchRepository matchRepository) {
        this.commentaryRepository = commentaryRepository;
        this.matchRepository = matchRepository;
    }

    @Async
    @Transactional
    public void generateCommentary(Ball ball) {

        String text;

        if (Boolean.TRUE.equals(ball.getWicket())) {
            text = "OUT! A wicket falls in innings "
                    + ball.getInnings() + ".";
        } else if (ball.getRuns() == 4) {
            text = "FOUR! A boundary brings four runs.";
        } else if (ball.getRuns() == 6) {
            text = "SIX! A huge hit clears the boundary.";
        } else if (ball.getRuns() == 0) {
            text = "Dot ball. No runs added.";
        } else {
            text = ball.getRuns() + " run(s) added to the total.";
        }

        Commentary commentary = new Commentary();

        commentary.setMatch(
                matchRepository.findById(ball.getMatch().getId())
                        .orElseThrow()
        );

        commentary.setBall(ball);
        commentary.setText(text);

        commentaryRepository.save(commentary);
    }
}