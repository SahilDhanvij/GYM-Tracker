import * as SecureStore from "expo-secure-store";
import { create } from "zustand";
import { auth as authApi, User } from "../services/api";

const TOKEN_KEY = "gym_tracker_jwt";

type AuthState = {
  token: string | null;
  user: User | null;
  isLoading: boolean;
  login: (email: string, password: string) => Promise<void>;
  register: (email: string, username: string, password: string) => Promise<void>;
  logout: () => Promise<void>;
  loadToken: () => Promise<void>;
};

export const useAuthStore = create<AuthState>((set) => ({
  token: null,
  user: null,
  isLoading: true,

  login: async (email, password) => {
    set({ isLoading: true });
    try {
      const res = await authApi.login(email, password);
      await SecureStore.setItemAsync(TOKEN_KEY, res.token);
      set({ token: res.token, user: res.user, isLoading: false });
    } catch (e) {
      set({ isLoading: false });
      throw e;
    }
  },

  register: async (email, username, password) => {
    set({ isLoading: true });
    try {
      const res = await authApi.register(email, username, password);
      await SecureStore.setItemAsync(TOKEN_KEY, res.token);
      set({ token: res.token, user: res.user, isLoading: false });
    } catch (e) {
      set({ isLoading: false });
      throw e;
    }
  },

  logout: async () => {
    await SecureStore.deleteItemAsync(TOKEN_KEY).catch(() => undefined);
    set({ token: null, user: null });
  },

  loadToken: async () => {
    set({ isLoading: true });
    try {
      const stored = await SecureStore.getItemAsync(TOKEN_KEY);
      if (stored) {
        set({ token: stored, user: null, isLoading: false });
      } else {
        set({ token: null, user: null, isLoading: false });
      }
    } catch {
      set({ token: null, user: null, isLoading: false });
    }
  },
}));
