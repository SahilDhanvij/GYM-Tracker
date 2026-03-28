import axios, { AxiosError, InternalAxiosRequestConfig } from "axios";
import { router } from "expo-router";

export const API_BASE_URL =
  process.env.EXPO_PUBLIC_API_URL ?? "http://10.0.2.2:8080/api/v1";

export type User = {
  id: number;
  email: string;
  username: string;
};

export type LoginResponse = { token: string; user: User };
export type RegisterResponse = { token: string; user: User };

export type ExerciseLog = {
  name: string;
  sets: number;
  reps: number;
  weightKg: number;
};

export type WorkoutLogPayload = {
  name: string;
  exercises: ExerciseLog[];
};

export type ExerciseResponse = {
  id: number;
  name: string;
  sets: number;
  reps: number;
  weightKg: number;
  oneRm: number;
};

export type WorkoutResponse = {
  id: number;
  name: string;
  performedAt: string;
  durationMinutes: number | null;
  exercises: ExerciseResponse[];
  createdAt: string;
};

export type ScoreData = {
  strengthScore: number;
  enduranceScore: number;
  consistencyScore: number;
  totalScore: number;
  scoredDate: string;
};

export type DashboardData = {
  hybridScore: ScoreData | null;
  rank: number;
  totalUsers: number;
  lastWorkout: { id: number; name: string; performedAt: string } | null;
  lastRun: {
    name: string;
    distanceMeters: number;
    startDate: string;
  } | null;
  streakDays: number;
};

export type LeaderboardEntry = {
  rank: number;
  username: string;
  totalScore: number;
};

export type LeaderboardResponse = {
  userRank: number;
  userScore: number;
  entries: LeaderboardEntry[];
};

export type PlanExercise = {
  id?: number;
  name: string;
  sets: number;
  reps: number;
  notes?: string;
};

export type PlanDay = {
  id?: number;
  dayOfWeek: number;
  focus: string;
  exercises: PlanExercise[];
};

export type TrainingPlan = {
  id: number;
  name: string;
  startDate: string;
  weeks: number;
  active: boolean;
  days: PlanDay[];
};

const client = axios.create({
  baseURL: API_BASE_URL,
  headers: { "Content-Type": "application/json" },
  timeout: 30000,
});

client.interceptors.request.use((config: InternalAxiosRequestConfig) => {
  const { useAuthStore } = require("../store/authStore");
  const token = useAuthStore.getState().token;
  if (token) {
    config.headers.Authorization = `Bearer ${token}`;
  }
  return config;
});

client.interceptors.response.use(
  (res) => res,
  async (error: AxiosError) => {
    const url = String(error.config?.url ?? "");
    const isAuthRoute = url.includes("/auth/login") || url.includes("/auth/register");
    if (error.response?.status === 401 && !isAuthRoute) {
      const { useAuthStore } = require("../store/authStore");
      await useAuthStore.getState().logout();
      router.replace("/auth/login");
    }
    return Promise.reject(error);
  }
);

export const auth = {
  login: (email: string, password: string) =>
    client.post<LoginResponse>("/auth/login", { email, password }).then((r) => r.data),
  register: (email: string, username: string, password: string) =>
    client
      .post<RegisterResponse>("/auth/register", { email, username, password })
      .then((r) => r.data),
};

export const workouts = {
  log: (data: WorkoutLogPayload) =>
    client.post<WorkoutResponse>("/workouts", data).then((r) => r.data),
  list: (page = 0, size = 10) =>
    client
      .get<{ content: WorkoutResponse[]; totalElements: number }>("/workouts", {
        params: { page, size },
      })
      .then((r) => r.data),
  latest: () =>
    client.get<WorkoutResponse | null>("/workouts/latest").then((r) => r.data).catch(() => null),
  suggestions: (query: string) =>
    client.get<string[]>("/workouts/exercises/suggestions", { params: { q: query } }).then((r) => r.data),
};

export const strava = {
  getAuthUrl: () =>
    client.get<{ url: string }>("/strava/auth-url").then((r) => r.data),
  callback: (code: string) =>
    client.post<{ connected: boolean; athleteId: number }>("/strava/callback", { code }).then((r) => r.data),
  sync: () =>
    client.post<{ synced: number; activities: unknown[] }>("/strava/sync").then((r) => r.data),
  activities: (page = 0, size = 10) =>
    client
      .get<{ content: unknown[]; totalElements: number }>("/strava/activities", {
        params: { page, size },
      })
      .then((r) => r.data),
};

export const score = {
  get: () =>
    client
      .get<{
        total: number;
        strength: number;
        endurance: number;
        consistency: number;
      }>("/score")
      .then((r) => r.data),
  recalculate: () => client.post("/score/recalculate").then((r) => r.data),
};

export const leaderboard = {
  get: (page = 0, size = 20) =>
    client
      .get<LeaderboardResponse>("/leaderboard", { params: { page, size } })
      .then((r) => r.data),
};

export const plans = {
  generate: (weeks: number, daysPerWeek: number) =>
    client.post<TrainingPlan>("/plans/generate", { weeks, daysPerWeek }).then((r) => r.data),
  active: () =>
    client.get<TrainingPlan>("/plans/active").then((r) => r.data).catch(() => null),
  update: (id: number, data: { name?: string; weeks?: number; days: PlanDay[] }) =>
    client.put<TrainingPlan>(`/plans/${id}`, data).then((r) => r.data),
  delete: (id: number) => client.delete(`/plans/${id}`).then((r) => r.data),
};

export const dashboard = {
  get: () => client.get<DashboardData>("/dashboard").then((r) => r.data),
};

export { client as apiClient };
