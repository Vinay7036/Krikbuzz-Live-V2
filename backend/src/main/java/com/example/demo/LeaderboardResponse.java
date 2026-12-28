
package com.example.demo;

public record LeaderboardResponse(
        Long userId,
        String name,
        Integer points
) {}
