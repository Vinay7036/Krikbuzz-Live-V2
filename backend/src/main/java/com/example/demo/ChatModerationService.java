
package com.example.demo;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Locale;

@Service
public class ChatModerationService {

    private final List<String> blockedWords = List.of(
            "spamword1",
            "spamword2",
            "badword1",
            "badword2"
    );

    public void checkMessage(String text) {

        if (text == null || text.trim().isEmpty()) {
            throw new ResponseStatusException(
                    HttpStatus.UNPROCESSABLE_ENTITY,
                    "Message cannot be empty"
            );
        }

        String message = text.toLowerCase(Locale.ROOT).trim();

        boolean blocked = blockedWords.stream()
                .anyMatch(message::contains);

        if (blocked) {
            throw new ResponseStatusException(
                    HttpStatus.UNPROCESSABLE_ENTITY,
                    "Message rejected by moderation"
            );
        }
    }
}
