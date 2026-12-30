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

        String extraType = ball.getExtraType();
        int runs = ball.getRuns();
        int extraRuns = ball.getExtraRuns();
        int totalRuns = ball.getTotalRuns();

        if (Boolean.TRUE.equals(ball.getWicket())) {

            text = "OUT! A wicket falls in innings "
                    + ball.getInnings() + ".";

        } else if ("WIDE".equals(extraType)) {

            text = "WIDE! " + extraRuns
                    + " extra run(s) added.";

        } else if ("NO_BALL".equals(extraType)) {

            text = "NO BALL! " + totalRuns
                    + " total run(s) added.";

        } else if ("BYE".equals(extraType)) {

            text = "BYES! " + extraRuns
                    + " extra run(s) added.";

        } else if ("LEG_BYE".equals(extraType)) {

            text = "LEG BYES! " + extraRuns
                    + " extra run(s) added.";

        } else if (runs == 4) {

            text = "FOUR! A boundary brings four runs.";

        } else if (runs == 6) {

            text = "SIX! A huge hit clears the boundary.";

        } else if (runs == 0) {

            text = "Dot ball. No runs added.";

        } else {

            text = runs + " run(s) added to the total.";
        }

        Commentary commentary = new Commentary();

        commentary.setMatch(
                matchRepository.findById(
                        ball.getMatch().getId()
                ).orElseThrow()
        );

        commentary.setBall(ball);
        commentary.setText(text);

        commentaryRepository.save(commentary);
    }
}