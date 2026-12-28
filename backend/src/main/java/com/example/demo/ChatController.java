
package com.example.demo;

import jakarta.validation.Valid;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/matches")
public class ChatController {

    private final ChatService chatService;

    public ChatController(ChatService chatService) {
        this.chatService = chatService;
    }

    @PostMapping("/{id}/chat")
    public ChatResponse sendMessage(
            @PathVariable Long id,
            @Valid @RequestBody ChatRequest request,
            Authentication authentication) {

        return chatService.sendMessage(
                id,
                authentication.getName(),
                request
        );
    }

    @GetMapping("/{id}/chat")
    public List<ChatResponse> getChatHistory(@PathVariable Long id) {
        return chatService.getChatHistory(id);
    }
}
