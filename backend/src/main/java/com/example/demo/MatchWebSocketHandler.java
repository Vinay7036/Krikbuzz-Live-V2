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
    private final ObjectMapper objectMapper;

    private final Map<Long, Set<WebSocketSession>> sessions =
            new ConcurrentHashMap<>();

    private final Map<Long, Object> matchLocks =
            new ConcurrentHashMap<>();

    public MatchWebSocketHandler(
            BallRepository ballRepository,
            ObjectMapper objectMapper) {

        this.ballRepository = ballRepository;
        this.objectMapper = objectMapper;
    }

    @Override
    public void afterConnectionEstablished(WebSocketSession session)
            throws Exception {

        Map<String, String> params = getQueryParams(session);

        Long matchId = Long.parseLong(params.get("matchId"));
        int since = Integer.parseInt(params.getOrDefault("since", "0"));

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
                sendBall(session, ball);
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
                    }

                } catch (Exception e) {

                    try {
                        session.close();
                    } catch (Exception ignored) {
                    }

                    matchSessions.remove(session);
                }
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
                        }

                    } catch (Exception e) {

                        try {
                            session.close();
                        } catch (Exception ignored) {
                        }

                        matchSessions.remove(session);
                    }
                }

            } catch (Exception e) {

                throw new IllegalStateException(
                        "Could not broadcast chat message", e
                );
            }
        }
    }

    // Sends complete ball information, including extras.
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

        String query = session.getUri().getQuery();

        if (query != null) {

            for (String part : query.split("&")) {

                String[] pair = part.split("=", 2);

                if (pair.length == 2) {

                    params.put(
                            URLDecoder.decode(
                                    pair[0], StandardCharsets.UTF_8
                            ),
                            URLDecoder.decode(
                                    pair[1], StandardCharsets.UTF_8
                            )
                    );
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

            Set<WebSocketSession> matchSessions = sessions.get(matchId);

            if (matchSessions != null) {
                matchSessions.remove(session);
            }
        }
    }
}