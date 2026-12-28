package com.example.demo;

import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/matches")
public class AskController {

    private final AskService askService;

    public AskController(AskService askService) {
        this.askService = askService;
    }

    @PostMapping("/{id}/ask")
    public AskResponse askQuestion(
            @PathVariable Long id,
            @Valid @RequestBody AskRequest request) {

        return askService.answerQuestion(id, request);
    }
}