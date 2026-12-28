package com.example.demo;

import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/matches")
public class CommentaryController {

    private final CommentaryRepository commentaryRepository;

    public CommentaryController(CommentaryRepository commentaryRepository) {
        this.commentaryRepository = commentaryRepository;
    }

    @GetMapping("/{id}/commentary")
    public List<CommentaryResponse> getCommentary(@PathVariable Long id) {

        return commentaryRepository
                .findByMatchIdOrderByCreatedAtDesc(id)
                .stream()
                .map(CommentaryResponse::new)
                .toList();
    }
}