# GYM Tracker — Hybrid Athlete Training App

A mobile-first application for hybrid athletes who combine strength training and endurance running. Track workouts, sync Strava runs, compute a Hybrid Score, and compete on a global leaderboard.

## Tech Stack

| Layer | Technology |
|-------|-----------|
| Mobile | React Native (Expo), NativeWind, Zustand, Expo Router |
| Backend | Spring Boot 3.2 (Java 17), Spring Security, Spring Data JPA |
| Database | PostgreSQL |
| Auth | JWT (7-day expiry) |
| Integration | Strava API (OAuth2) |

## Project Structure

```
GYM-Tracker/
├── backend/          # Spring Boot REST API
│   └── src/main/
│       ├── java/com/gymtracker/
│       │   ├── config/       # Security, JWT filter, CORS
│       │   ├── controller/   # REST endpoints
│       │   ├── dto/          # Request/response objects
│       │   ├── model/        # JPA entities
│       │   ├── repository/   # Data access
│       │   ├── service/      # Business logic
│       │   └── util/         # JWT utility
│       └── resources/
│           ├── application.yml
│           └── schema.sql
├── mobile/           # Expo React Native app
│   ├── app/          # File-based routing (Expo Router)
│   │   ├── (tabs)/   # Dashboard, Log, Leaderboard, Plan
│   │   └── auth/     # Login, Register
│   ├── components/   # Reusable UI components
│   ├── services/     # API client (Axios)
│   └── store/        # Zustand state management
```

## Prerequisites

- Java 17+
- Maven 3.8+
- Node.js 18+
- PostgreSQL 15+
- Expo CLI (`npm install -g expo-cli`)
- Android Studio or Xcode (for emulator)

## Backend Setup

1. Create the PostgreSQL database:

```bash
createdb gymtracker
```

2. Configure environment variables (or use defaults):

```bash
export DB_USERNAME=postgres
export DB_PASSWORD=postgres
export JWT_SECRET=your-256-bit-secret-key-here
export STRAVA_CLIENT_ID=your_strava_client_id
export STRAVA_CLIENT_SECRET=your_strava_client_secret
```

3. Build and run:

```bash
cd backend
mvn spring-boot:run
```

The API starts at `http://localhost:8080/api/v1`.

## Mobile Setup

1. Install dependencies:

```bash
cd mobile
npm install
```

2. Configure API URL (optional — defaults to Android emulator localhost):

```bash
export EXPO_PUBLIC_API_URL=http://10.0.2.2:8080/api/v1
```

3. Start the dev server:

```bash
npx expo start
```

## API Endpoints

| Method | Path | Description |
|--------|------|-------------|
| POST | `/api/v1/auth/register` | Register new user |
| POST | `/api/v1/auth/login` | Login |
| POST | `/api/v1/workouts` | Log a workout |
| GET | `/api/v1/workouts` | Workout history (paginated) |
| GET | `/api/v1/workouts/latest` | Last workout |
| GET | `/api/v1/workouts/exercises/suggestions` | Exercise name autocomplete |
| GET | `/api/v1/strava/auth-url` | Strava OAuth URL |
| POST | `/api/v1/strava/callback` | Exchange Strava auth code |
| POST | `/api/v1/strava/sync` | Sync Strava activities |
| GET | `/api/v1/score` | Current hybrid score |
| POST | `/api/v1/score/recalculate` | Force recalculate |
| GET | `/api/v1/leaderboard` | Global leaderboard |
| GET | `/api/v1/dashboard` | Aggregated dashboard data |
| POST | `/api/v1/plans/generate` | Generate training plan |
| GET | `/api/v1/plans/active` | Active training plan |
| PUT | `/api/v1/plans/{id}` | Update plan |
| DELETE | `/api/v1/plans/{id}` | Delete plan |

## Hybrid Score Formula

```
Total = (Strength × 0.5) + (Endurance × 0.4) + (Consistency × 0.1)

Strength (0–100):  Top 5 exercise 1RMs normalized against benchmarks
Endurance (0–100): Best 5K time + weekly distance bonus
Consistency (0–100): Active days in last 30 days / 30
```

## Strava Integration

1. Create a Strava API application at https://www.strava.com/settings/api
2. Set the redirect URI to `gymtracker://strava/callback`
3. Add your Client ID and Secret to environment variables
4. Users connect Strava from the Dashboard screen
