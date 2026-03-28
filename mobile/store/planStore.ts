import { create } from "zustand";
import { plans as plansApi, PlanDay, TrainingPlan } from "../services/api";

type PlanState = {
  activePlan: TrainingPlan | null;
  isLoading: boolean;
  fetchPlan: () => Promise<void>;
  generatePlan: (weeks: number, daysPerWeek: number) => Promise<void>;
  updatePlan: (id: number, data: { name?: string; weeks?: number; days: PlanDay[] }) => Promise<void>;
  deletePlan: (id: number) => Promise<void>;
};

export const usePlanStore = create<PlanState>((set) => ({
  activePlan: null,
  isLoading: false,

  fetchPlan: async () => {
    set({ isLoading: true });
    try {
      const plan = await plansApi.active();
      set({ activePlan: plan, isLoading: false });
    } catch (e) {
      set({ isLoading: false });
      throw e;
    }
  },

  generatePlan: async (weeks, daysPerWeek) => {
    set({ isLoading: true });
    try {
      const plan = await plansApi.generate(weeks, daysPerWeek);
      set({ activePlan: plan, isLoading: false });
    } catch (e) {
      set({ isLoading: false });
      throw e;
    }
  },

  updatePlan: async (id, data) => {
    set({ isLoading: true });
    try {
      const updated = await plansApi.update(id, data);
      set({ activePlan: updated, isLoading: false });
    } catch (e) {
      set({ isLoading: false });
      throw e;
    }
  },

  deletePlan: async (id) => {
    set({ isLoading: true });
    try {
      await plansApi.delete(id);
      set({ activePlan: null, isLoading: false });
    } catch (e) {
      set({ isLoading: false });
      throw e;
    }
  },
}));
