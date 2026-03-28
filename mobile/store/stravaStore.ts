import * as AuthSession from "expo-auth-session";
import * as WebBrowser from "expo-web-browser";
import * as Linking from "expo-linking";
import { create } from "zustand";
import { strava as stravaApi } from "../services/api";

WebBrowser.maybeCompleteAuthSession();

type StravaState = {
  connected: boolean;
  activities: unknown[];
  isLoading: boolean;
  connect: () => Promise<void>;
  handleCallback: (code: string) => Promise<void>;
  sync: () => Promise<void>;
  fetchActivities: (page?: number) => Promise<void>;
  setConnected: (v: boolean) => void;
};

const redirectUri = AuthSession.makeRedirectUri({
  scheme: "gymtracker",
  path: "strava-callback",
});

export const useStravaStore = create<StravaState>((set, get) => ({
  connected: false,
  activities: [],
  isLoading: false,

  setConnected: (v) => set({ connected: v }),

  connect: async () => {
    set({ isLoading: true });
    try {
      const { url } = await stravaApi.getAuthUrl();
      const result = await WebBrowser.openAuthSessionAsync(url, redirectUri);
      if (result.type === "success" && result.url) {
        const parsed = Linking.parse(result.url);
        const code =
          (typeof parsed.queryParams?.code === "string" && parsed.queryParams.code) ||
          (Array.isArray(parsed.queryParams?.code) ? parsed.queryParams.code[0] : null);
        if (code) {
          await get().handleCallback(code);
        }
      }
    } finally {
      set({ isLoading: false });
    }
  },

  handleCallback: async (code) => {
    set({ isLoading: true });
    try {
      const res = await stravaApi.callback(code);
      set({ connected: res.connected, isLoading: false });
    } catch (e) {
      set({ isLoading: false });
      throw e;
    }
  },

  sync: async () => {
    set({ isLoading: true });
    try {
      await stravaApi.sync();
      set({ isLoading: false });
    } catch (e) {
      set({ isLoading: false });
      throw e;
    }
  },

  fetchActivities: async (page = 0) => {
    set({ isLoading: true });
    try {
      const res = await stravaApi.activities(page);
      set({ activities: res.content, isLoading: false });
    } catch (e) {
      set({ isLoading: false });
      throw e;
    }
  },
}));
