import { create } from "zustand";
import { dashboard as dashboardApi, DashboardData, ScoreData } from "../services/api";

type ScoreState = {
  score: ScoreData | null;
  rank: number;
  totalUsers: number;
  lastWorkout: DashboardData["lastWorkout"];
  lastRun: DashboardData["lastRun"];
  streakDays: number;
  isLoading: boolean;
  fetchDashboard: () => Promise<void>;
};

export const useScoreStore = create<ScoreState>((set) => ({
  score: null,
  rank: 0,
  totalUsers: 0,
  lastWorkout: null,
  lastRun: null,
  streakDays: 0,
  isLoading: false,

  fetchDashboard: async () => {
    set({ isLoading: true });
    try {
      const d = await dashboardApi.get();
      set({
        score: d.hybridScore,
        rank: d.rank,
        totalUsers: d.totalUsers,
        lastWorkout: d.lastWorkout,
        lastRun: d.lastRun,
        streakDays: d.streakDays,
        isLoading: false,
      });
    } catch (e) {
      set({ isLoading: false });
      throw e;
    }
  },
}));
