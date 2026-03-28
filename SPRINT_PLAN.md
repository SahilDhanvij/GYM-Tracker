# MVP Sprint Plan — 10 Days

## Day 1: Project Bootstrap + Database

**Backend**
- Initialize Spring Boot project, verify pom.xml compiles
- Set up PostgreSQL database and run schema.sql
- Verify `mvn spring-boot:run` starts without errors
- Configure application.yml with local DB credentials

**Mobile**
- Run `npm install` in mobile/
- Verify `npx expo start` launches
- Confirm NativeWind styling renders on emulator

**Deliverable**: Both projects start cleanly; database tables exist.

---

## Day 2: Authentication (Backend + Mobile)

**Backend**
- Test AuthController: POST /register, POST /login
- Verify JWT generation and validation
- Test JwtAuthFilter blocks unauthenticated requests

**Mobile**
- Wire login and register screens to API
- Verify JWT stored in SecureStore
- Test auth guard: unauthenticated users see login, authenticated users see tabs

**Deliverable**: Full register → login → authenticated session flow working end-to-end.

---

## Day 3: Workout Logging (Backend)

**Backend**
- Test WorkoutController: POST /workouts with nested exercises
- Verify 1RM calculation (Epley formula)
- Test GET /workouts (paginated), GET /workouts/latest
- Test GET /workouts/exercises/suggestions autocomplete

**Deliverable**: All workout CRUD endpoints tested via Postman/curl.

---

## Day 4: Workout Logging (Mobile)

**Mobile**
- Wire Log Workout screen to API
- Test exercise row add/remove
- Test autocomplete suggestions with debounce
- Test save workflow: fill form → save → success alert → clear
- Measure time to log a workout (target: <10 seconds)

**Deliverable**: Workout logging fully functional on device/emulator.

---

## Day 5: Hybrid Score Engine

**Backend**
- Test ScoreService.recalculate() with seeded data
- Verify strength score: insert exercises with known 1RMs, check normalized output
- Verify endurance score: insert Strava activities with known 5K times
- Verify consistency score: insert activities across different days
- Verify total = strength×0.5 + endurance×0.4 + consistency×0.1
- Test auto-recalculate triggers after workout log

**Deliverable**: Score engine produces correct values for known test data.

---

## Day 6: Dashboard + Score Display

**Backend**
- Test GET /dashboard composite endpoint
- Verify streak calculation

**Mobile**
- Wire Dashboard screen to /dashboard endpoint
- Display ScoreCard with strength/endurance/consistency bars
- Display rank, last workout, last run, streak
- Test pull-to-refresh

**Deliverable**: Dashboard shows real score data from backend.

---

## Day 7: Leaderboard

**Backend**
- Test GET /leaderboard with multiple users
- Verify ranking order and user's own rank

**Mobile**
- Wire Leaderboard screen to API
- Test FlatList rendering with top-3 highlighting
- Test pull-to-refresh

**Deliverable**: Leaderboard showing ranked users with scores.

---

## Day 8: Strava Integration

**Backend**
- Register Strava API application
- Test GET /strava/auth-url returns valid OAuth URL
- Test POST /strava/callback exchanges code for tokens
- Test POST /strava/sync fetches and stores activities
- Test token refresh flow

**Mobile**
- Wire "Connect Strava" button on Dashboard
- Test expo-auth-session opens browser, receives deep-link callback
- Test sync after connecting
- Verify score recalculates after sync

**Deliverable**: Full Strava OAuth flow working; activities synced and visible.

---

## Day 9: Training Plan Generator

**Backend**
- Test POST /plans/generate with various weeks/daysPerWeek combos
- Test GET /plans/active
- Test PUT /plans/:id (edit plan)
- Test DELETE /plans/:id

**Mobile**
- Wire Plan screen: generate, display, edit, save
- Test week/day picker UI
- Test inline editing of exercises
- Test "Generate new plan" with confirmation

**Deliverable**: Training plans can be generated, viewed, and edited.

---

## Day 10: Polish + Integration Testing

**Full Stack**
- End-to-end flow: Register → Log workouts → Connect Strava → View score → Check leaderboard → Generate plan
- Fix any remaining bugs from E2E testing
- Test on both Android emulator and iOS simulator (if available)
- Verify error handling: network failures, invalid inputs, expired tokens
- Review API response times (target: <500ms per request)
- Final code cleanup: remove dead code, verify no hardcoded secrets

**Deliverable**: MVP ready for demo. All 6 core features functional.

---

## Risk Mitigations

| Risk | Mitigation |
|------|-----------|
| Strava API rate limits | Cache activities locally, sync on-demand only |
| Score edge cases (no data) | Return 0 scores gracefully, show "Not ranked yet" |
| JWT expiry mid-session | 401 interceptor auto-logs out, redirects to login |
| Slow API on mobile | 30s timeout, loading spinners, pull-to-refresh |
