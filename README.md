# 🏏 Krikbuzz Live

A real-time cricket match centre built with React and Spring Boot.

## Features

- JWT authentication and role-based access
- Live cricket scoreboard
- Ball-by-ball delivery storage
- WebSocket live score updates
- Over predictions and leaderboard
- Fan chat with moderation and rate limiting
- Ask the Match using stored match data

## Technology Stack

| Component | Technology |
|---|---|
| Frontend | React, Vite, JavaScript, CSS |
| Backend | Java 21, Spring Boot |
| Security | Spring Security, JWT |
| Database | H2 (development) |
| ORM | Spring Data JPA |
| Build Tool | Maven |

## Run Locally

### Prerequisites

- Java 21
- Node.js and npm

### 1. Start the Backend

Open a terminal:

```powershell
cd backend
.\mvnw.cmd spring-boot:run
```

Backend: http://localhost:8080

### 2. Start the Frontend

Open another terminal:

```powershell
cd frontend
npm install
npm run dev
```

Frontend: http://localhost:5173

## Main API Endpoints

| Method | Endpoint | Purpose |
|---|---|---|
| GET | `/api/health` | Health check |
| POST | `/api/auth/signup` | Register |
| POST | `/api/auth/login` | Login |
| GET | `/api/matches` | List matches |
| GET | `/api/matches/{id}/balls` | Get deliveries |
| GET | `/api/matches/{id}/scoreboard` | Get scoreboard |
| POST | `/api/matches/{id}/predictions` | Submit prediction |
| GET | `/api/matches/{id}/leaderboard` | Get leaderboard |
| POST | `/api/matches/{id}/chat` | Send chat message |
| POST | `/api/matches/{id}/ask` | Ask about match data |

WebSocket: `/ws?matchId={id}&since={seq}`

## Development Notes and Limitations

- H2 currently uses in-memory storage. Data resets when the backend restarts.
- Ask the Match currently uses rule-based responses from stored match data.
- Chat moderation currently uses keyword-based checks.
- Persistent database storage and production environment configuration are required before deployment.
- WebSocket reconnection and missed-delivery recovery require further validation.

## Project

Developed for the AccioJob India AI Open Round 2.