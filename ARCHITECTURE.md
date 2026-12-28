# Krikbuzz Live – Architecture

## System Overview

Krikbuzz Live uses a React frontend and a Java Spring Boot backend.

## System Architecture

```text
User Browser
    |
    v
React + Vite Frontend
    |
    | REST API (HTTP)
    v
Spring Boot Backend
    |
    +---- Spring Security + JWT Authentication
    |
    +---- Match Controller
    |
    +---- Ball Service
    |
    +---- Prediction and Leaderboard Services
    |
    +---- Chat and Moderation Services
    |
    +---- Ask the Match Service
    |
    v
H2 Database

Spring Boot Backend
    |
    | WebSocket
    v
React Frontend
    |
    v
Live Score Updates
```

## Technology Stack

- Frontend: React, Vite, JavaScript, CSS
- Backend: Java 21, Spring Boot
- Security: Spring Security, JWT
- Database: H2 (in-memory development database)
- Data Access: Spring Data JPA
- Real-time Communication: WebSocket
- Build Tool: Maven

## Important Notes

- H2 currently uses in-memory storage.
- Ask the Match uses rule-based responses based on stored match data.
- Chat moderation uses keyword-based checks.
- Persistent database configuration is required for production deployment.