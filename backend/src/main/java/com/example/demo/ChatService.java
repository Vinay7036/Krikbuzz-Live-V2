
package com.example.demo;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;

import java.time.Instant;
import java.util.ArrayDeque;
import java.util.Deque;
import java.util.List;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class ChatService {

    private final ChatRepository chatRepository;
    private final MatchRepository matchRepository;
    private final UserRepository userRepository;
    private final ChatModerationService moderationService;
    private final MatchWebSocketHandler webSocketHandler;

    private final ConcurrentHashMap<Long, Deque<Instant>> userMessages =
            new ConcurrentHashMap<>();

    public ChatService(
            ChatRepository chatRepository,
            MatchRepository matchRepository,
            UserRepository userRepository,
            ChatModerationService moderationService,
            MatchWebSocketHandler webSocketHandler) {

        this.chatRepository = chatRepository;
        this.matchRepository = matchRepository;
        this.userRepository = userRepository;
        this.moderationService = moderationService;
        this.webSocketHandler = webSocketHandler;
    }

    @Transactional
    public ChatResponse sendMessage(
            Long matchId,
            String email,
            ChatRequest request) {

        moderationService.checkMessage(request.getText());

        AppUser user = userRepository.findByEmail(email)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "User not found"));

        Match match = matchRepository.findById(matchId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Match not found"));

        checkRateLimit(user.getId());

        ChatMessage message = new ChatMessage();
        message.setMatch(match);
        message.setUser(user);
        message.setText(request.getText().trim());

        ChatMessage savedMessage = chatRepository.save(message);

        ChatResponse response = new ChatResponse(savedMessage);

        // Broadcast only after the database transaction commits.
        TransactionSynchronizationManager.registerSynchronization(
                new TransactionSynchronization() {
                    @Override
                    public void afterCommit() {
                        webSocketHandler.broadcastChat(matchId, response);
                    }
                }
        );

        return response;
    }

    @Transactional(readOnly = true)
    public List<ChatResponse> getChatHistory(Long matchId) {

        if (!matchRepository.existsById(matchId)) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND, "Match not found");
        }

        return chatRepository
                .findTop50ByMatchIdOrderByCreatedAtDesc(matchId)
                .stream()
                .sorted((a, b) -> a.getCreatedAt().compareTo(b.getCreatedAt()))
                .map(ChatResponse::new)
                .toList();
    }

    private void checkRateLimit(Long userId) {

        Deque<Instant> timestamps = userMessages.computeIfAbsent(
                userId, id -> new ArrayDeque<>());

        synchronized (timestamps) {

            Instant now = Instant.now();

            while (!timestamps.isEmpty()
                    && timestamps.peekFirst().isBefore(now.minusSeconds(10))) {
                timestamps.removeFirst();
            }

            if (timestamps.size() >= 5) {
                throw new ResponseStatusException(
                        HttpStatus.TOO_MANY_REQUESTS,
                        "Maximum 5 messages allowed in 10 seconds"
                );
            }

            timestamps.addLast(now);
        }
    }
}
