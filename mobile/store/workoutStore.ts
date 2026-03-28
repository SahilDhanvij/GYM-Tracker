import { create } from "zustand";
import {
  workouts as workoutsApi,
  WorkoutResponse,
  WorkoutLogPayload,
} from "../services/api";

type WorkoutState = {
  lastWorkout: WorkoutResponse | null;
  history: WorkoutResponse[];
  suggestions: string[];
  isLogging: boolean;
  logWorkout: (data: WorkoutLogPayload) => Promise<void>;
  fetchHistory: (page?: number) => Promise<void>;
  fetchLatest: () => Promise<void>;
  fetchSuggestions: (query: string) => Promise<void>;
};

export const useWorkoutStore = create<WorkoutState>((set) => ({
  lastWorkout: null,
  history: [],
  suggestions: [],
  isLogging: false,

  logWorkout: async (data) => {
    set({ isLogging: true });
    try {
      const created = await workoutsApi.log(data);
      set((s) => ({
        lastWorkout: created,
        history: [created, ...s.history.filter((w) => w.id !== created.id)],
        isLogging: false,
      }));
    } catch (e) {
      set({ isLogging: false });
      throw e;
    }
  },

  fetchHistory: async (page = 0) => {
    const res = await workoutsApi.list(page);
    set({ history: res.content });
  },

  fetchLatest: async () => {
    const w = await workoutsApi.latest();
    set({ lastWorkout: w });
  },

  fetchSuggestions: async (query) => {
    if (!query.trim()) {
      set({ suggestions: [] });
      return;
    }
    const list = await workoutsApi.suggestions(query);
    set({ suggestions: list });
  },
}));
