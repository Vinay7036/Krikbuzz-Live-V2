
package com.example.demo;

public record ScoreboardResponse(
        Integer innings,
        Integer runs,
        Integer wickets,
        Integer legalBalls,
        String overs
) {
}
