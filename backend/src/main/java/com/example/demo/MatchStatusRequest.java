package com.example.demo;

import jakarta.validation.constraints.NotBlank;

public class MatchStatusRequest {

    @NotBlank(message = "Match status is required")
    private String status;

    public MatchStatusRequest() {
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }
}