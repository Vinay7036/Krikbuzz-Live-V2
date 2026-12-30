# 🏏 Krikbuzz Live V2

A real-time cricket match centre built with React and Spring Boot, featuring live scoring, ball-by-ball commentary, fan interaction and match insights.

## Features

- JWT authentication using HttpOnly cookies
- Role-based access for FAN and ADMIN
- Admin match management and live scoring
- Ball-by-ball commentary and score updates
- WebSocket-based live communication
- Fan chat with rate limiting and moderation
- Over predictions and leaderboard
- Ask the Match using stored match data
- Persistent H2 database storage

## Technology Stack

| Component | Technology |
|---|---|
| Frontend | React, Vite, JavaScript, CSS |
| Backend | Java 21, Spring Boot |
| Security | Spring Security, JWT |
| Authentication | HttpOnly cookies |
| Database | H2 file-based database |
| ORM | Spring Data JPA |
| Build Tool | Maven |
| Real-time | WebSocket |

## Prerequisites

- Java 21
- Node.js and npm
- Git

## Run Locally

### 1. Backend

Open PowerShell:

```powershell
cd D:\Krikbuzz-Live-V2\backend
```

Set a JWT secret for the current terminal session:

```powershell
$bytes = New-Object byte[] 64
$rng = [System.Security.Cryptography.RandomNumberGenerator]::Create()
$rng.GetBytes($bytes)
$env:JWT_SECRET = [Convert]::ToBase64String($bytes)
$rng.Dispose()
```

Start the backend:

```powershell
.\mvnw.cmd spring-boot:run
```

Backend: http://localhost:8080

### 2. Frontend

Open a second terminal:

```powershell
cd D:\Krikbuzz-Live-V2\frontend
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
| GET | `/api/auth/me` | Current authenticated user |
| POST | `/api/auth/logout` | Logout |
| GET | `/api/matches` | List matches |
| GET | `/api/matches/{id}/balls` | Get deliveries |
| GET | `/api/matches/{id}/scoreboard` | Get scoreboard |
| POST | `/api/matches/{id}/predictions` | Submit prediction |
| GET | `/api/matches/{id}/leaderboard` | Get leaderboard |
| POST | `/api/matches/{id}/chat` | Send chat message |
| POST | `/api/matches/{id}/ask` | Ask about match data |

WebSocket endpoint: `/ws?matchId={id}&since={seq}`

## Database

The application uses file-based H2 storage:

`./data/krikbuzzdb`

Unlike in-memory storage, database records persist across normal backend restarts.

## Security Notes

- JWT authentication uses HttpOnly cookies.
- Role-based authorization protects administrative operations.
- Origin validation protects state-changing browser requests.
- CORS and WebSocket origins are configured for local development.
- Never commit passwords, JWT secrets or environment files.
- Production deployment requires updating the allowed frontend origin, CORS and WebSocket origin settings, and enabling secure cookie settings for HTTPS.

## Build and Test

Backend tests:

```powershell
cd backend
.\mvnw.cmd clean test
```

Frontend production build:

```powershell
cd frontend
npm run build
```

## Current Limitations

- H2 is used for the current development database; production database migration may be appropriate.
- Ask the Match uses rule-based responses based on stored match data.
- Chat moderation uses keyword-based checks.
- Production deployment and HTTPS security configuration require separate validation.

## Project

Developed for the AccioJob India AI Open Round 2.
