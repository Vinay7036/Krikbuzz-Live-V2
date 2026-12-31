package com.example.demo;

import tools.jackson.databind.ObjectMapper;

import org.springframework.stereotype.Component;
import org.springframework.web.socket.CloseStatus;
import org.springframework.web.socket.TextMessage;
import org.springframework.web.socket.WebSocketSession;
import org.springframework.web.socket.handler.TextWebSocketHandler;

import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

@Component
public class MatchWebSocketHandler extends TextWebSocketHandler {

    private final BallRepository ballRepository;
    private final MatchRepository matchRepository;
    private final ObjectMapper objectMapper;

    private final Map<Long, Set<WebSocketSession>> sessions =
            new ConcurrentHashMap<>();

    private final Map<Long, Object> matchLocks =
            new ConcurrentHashMap<>();

    public MatchWebSocketHandler(
            BallRepository ballRepository,
            MatchRepository matchRepository,
            ObjectMapper objectMapper) {

        this.ballRepository = ballRepository;
        this.matchRepository = matchRepository;
        this.objectMapper = objectMapper;
    }

    @Override
    public void afterConnectionEstablished(WebSocketSession session)
            throws Exception {

        Map<String, String> params;

        try {
            params = getQueryParams(session);

            String matchIdValue = params.get("matchId");
            String sinceValue = params.getOrDefault("since", "0");

            if (matchIdValue == null || matchIdValue.isBlank()) {
                session.close(new CloseStatus(1008, "Missing matchId"));
                return;
            }

            long matchId = Long.parseLong(matchIdValue);
            int since = Integer.parseInt(sinceValue);

            if (matchId <= 0 || since < 0) {
                session.close(new CloseStatus(1008, "Invalid subscription"));
                return;
            }

            if (!matchRepository.existsById(matchId)) {
                session.close(new CloseStatus(1008, "Match not found"));
                return;
            }

            session.getAttributes().put("matchId", matchId);

            Object lock = matchLocks.computeIfAbsent(
                    matchId, id -> new Object()
            );

            synchronized (lock) {

                sessions.computeIfAbsent(
                        matchId, id -> ConcurrentHashMap.newKeySet()
                ).add(session);

                var missedBalls = ballRepository
                        .findByMatchIdAndSeqGreaterThanOrderBySeqAsc(
                                matchId, since
                        );

                for (Ball ball : missedBalls) {

                    if (!session.isOpen()) {
                        break;
                    }

                    sendBall(session, ball);
                }
            }

} catch (IllegalArgumentException e) {
            if (session.isOpen()) {
                session.close(
                        new CloseStatus(1008, "Invalid subscription parameters")
                );
            }
        }
    }

    public void broadcastBall(Ball ball) {

        Long matchId = ball.getMatch().getId();

        Object lock = matchLocks.computeIfAbsent(
                matchId, id -> new Object()
        );

        synchronized (lock) {

            Set<WebSocketSession> matchSessions = sessions.get(matchId);

            if (matchSessions == null) {
                return;
            }

            for (WebSocketSession session : matchSessions) {

                try {
                    if (session.isOpen()) {
                        sendBall(session, ball);
                    } else {
                        matchSessions.remove(session);
                    }

                } catch (Exception e) {

                    closeSession(session);
                    matchSessions.remove(session);
                }
            }

            if (matchSessions.isEmpty()) {
                sessions.remove(matchId, matchSessions);
            }
        }
    }

    public void broadcastChat(Long matchId, ChatResponse chatResponse) {

        Object lock = matchLocks.computeIfAbsent(
                matchId, id -> new Object()
        );

        synchronized (lock) {

            Set<WebSocketSession> matchSessions = sessions.get(matchId);

            if (matchSessions == null) {
                return;
            }

            try {

                String message = objectMapper.writeValueAsString(
                        Map.of("type", "chat", "message", chatResponse)
                );

                for (WebSocketSession session : matchSessions) {

                    try {
                        if (session.isOpen()) {
                            session.sendMessage(new TextMessage(message));
                        } else {
                            matchSessions.remove(session);
                        }

                    } catch (Exception e) {

                        closeSession(session);
                        matchSessions.remove(session);
                    }
                }

                if (matchSessions.isEmpty()) {
                    sessions.remove(matchId, matchSessions);
                }

            } catch (Exception e) {

                throw new IllegalStateException(
                        "Could not broadcast chat message", e
                );
            }
        }
    }

    private void closeSession(WebSocketSession session) {

        try {
            if (session.isOpen()) {
                session.close();
            }
        } catch (Exception ignored) {
        }
    }

    private void sendBall(WebSocketSession session, Ball ball)
            throws Exception {

        Map<String, Object> data = new java.util.LinkedHashMap<>();

        data.put("type", "ball");
        data.put("id", ball.getId());
        data.put("matchId", ball.getMatch().getId());
        data.put("seq", ball.getSeq());
        data.put("innings", ball.getInnings());
        data.put("overNumber", ball.getOverNumber());
        data.put("ballNumber", ball.getBallNumber());
        data.put("runs", ball.getRuns());
        data.put("extraType", ball.getExtraType());
        data.put("extraRuns", ball.getExtraRuns());
        data.put("totalRuns", ball.getTotalRuns());
        data.put("wicket", ball.getWicket());
        data.put("legalDelivery", ball.getLegalDelivery());

        String message = objectMapper.writeValueAsString(data);

        session.sendMessage(new TextMessage(message));
    }

    private Map<String, String> getQueryParams(WebSocketSession session) {

        Map<String, String> params = new ConcurrentHashMap<>();

        if (session.getUri() == null) {
            throw new IllegalArgumentException("Missing WebSocket URI");
        }

        String query = session.getUri().getRawQuery();

        if (query != null) {

            for (String part : query.split("&")) {

                String[] pair = part.split("=", 2);

                if (pair.length == 2) {

                    String key = URLDecoder.decode(
                            pair[0], StandardCharsets.UTF_8
                    );

                    String value = URLDecoder.decode(
                            pair[1], StandardCharsets.UTF_8
                    );

                    if (params.putIfAbsent(key, value) != null) {
                        throw new IllegalArgumentException(
                                "Duplicate query parameter"
                        );
                    }
                }
            }
        }

        return params;
    }

    @Override
    public void afterConnectionClosed(
            WebSocketSession session,
            CloseStatus status) {

        Long matchId = (Long) session.getAttributes().get("matchId");

        if (matchId != null) {

            Object lock = matchLocks.get(matchId);

            if (lock != null) {

                synchronized (lock) {

                    Set<WebSocketSession> matchSessions =
                            sessions.get(matchId);

                    if (matchSessions != null) {
                        matchSessions.remove(session);

                        if (matchSessions.isEmpty()) {
                            sessions.remove(matchId, matchSessions);
                        }
                    }
                }
            }
        }
    }
}