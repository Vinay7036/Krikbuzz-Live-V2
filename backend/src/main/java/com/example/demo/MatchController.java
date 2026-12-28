
package com.example.demo;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;

import jakarta.validation.Valid;
import java.util.List;

@RestController
@RequestMapping("/api/matches")
public class MatchController {

    private final MatchRepository matchRepository;
    private final BallRepository ballRepository;
    private final BallService ballService;
    private final ScoreboardService scoreboardService;

    public MatchController(
            MatchRepository matchRepository,
            BallRepository ballRepository,
            BallService ballService,
            ScoreboardService scoreboardService) {
        this.matchRepository = matchRepository;
        this.ballRepository = ballRepository;
        this.ballService = ballService;
        this.scoreboardService = scoreboardService;
    }

    @GetMapping
    public List<Match> getAllMatches() {
        return matchRepository.findAll();
    }

    @PostMapping
    public Match createMatch(@RequestBody Match match) {
        return matchRepository.save(match);
    }

    @PostMapping("/{id}/balls")
    public BallResponse recordBall(
            @PathVariable Long id,
            @Valid @RequestBody BallRequest request) {
        return new BallResponse(ballService.recordBall(id, request));
    }

    @GetMapping("/{id}/balls")
    public BallsResponse getBalls(
            @PathVariable Long id,
            @RequestParam(defaultValue = "0") Integer since) {
        List<BallResponse> balls = ballRepository
                .findByMatchIdAndSeqGreaterThanOrderBySeqAsc(id, since)
                .stream()
                .map(BallResponse::new)
                .toList();

        return new BallsResponse(balls);
    }

    @GetMapping("/{id}/scoreboard")
    public ScoreboardResponse getScoreboard(
            @PathVariable Long id,
            @RequestParam(defaultValue = "1") Integer innings) {
        return scoreboardService.getScoreboard(id, innings);
    }
}
