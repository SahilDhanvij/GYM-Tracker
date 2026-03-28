import { useCallback, useEffect, useState } from "react";
import {
  ActivityIndicator,
  Pressable,
  RefreshControl,
  ScrollView,
  Text,
  View,
} from "react-native";
import { SafeAreaView } from "react-native-safe-area-context";
import { ScoreCard } from "../../components/ScoreCard";
import { useScoreStore } from "../../store/scoreStore";
import { useStravaStore } from "../../store/stravaStore";

function formatTimeAgo(iso: string | undefined): string {
  if (!iso) return "—";
  const t = new Date(iso).getTime();
  if (Number.isNaN(t)) return "—";
  const sec = Math.max(0, Math.floor((Date.now() - t) / 1000));
  if (sec < 60) return "just now";
  const min = Math.floor(sec / 60);
  if (min < 60) return `${min}m ago`;
  const h = Math.floor(min / 60);
  if (h < 48) return `${h}h ago`;
  const d = Math.floor(h / 24);
  return `${d}d ago`;
}

export default function DashboardScreen() {
  const fetchDashboard = useScoreStore((s) => s.fetchDashboard);
  const score = useScoreStore((s) => s.score);
  const rank = useScoreStore((s) => s.rank);
  const totalUsers = useScoreStore((s) => s.totalUsers);
  const lastWorkout = useScoreStore((s) => s.lastWorkout);
  const lastRun = useScoreStore((s) => s.lastRun);
  const streakDays = useScoreStore((s) => s.streakDays);
  const isLoading = useScoreStore((s) => s.isLoading);
  const stravaConnected = useStravaStore((s) => s.connected);
  const connectStrava = useStravaStore((s) => s.connect);
  const stravaLoading = useStravaStore((s) => s.isLoading);
  const [refreshing, setRefreshing] = useState(false);

  useEffect(() => {
    fetchDashboard().catch(() => undefined);
  }, [fetchDashboard]);

  const onRefresh = useCallback(async () => {
    setRefreshing(true);
    try {
      await fetchDashboard();
    } finally {
      setRefreshing(false);
    }
  }, [fetchDashboard]);

  const total = score?.totalScore ?? 0;
  const strength = score?.strengthScore ?? 0;
  const endurance = score?.enduranceScore ?? 0;
  const consistency = score?.consistencyScore ?? 0;

  return (
    <SafeAreaView className="flex-1 bg-background" edges={["top"]}>
      <ScrollView
        className="flex-1 px-4 pt-2 pb-8"
        refreshControl={
          <RefreshControl refreshing={refreshing} onRefresh={onRefresh} tintColor="#6366f1" />
        }
      >
        <Text className="text-white text-2xl font-bold mb-4">Dashboard</Text>

        {isLoading && !score ? (
          <View className="py-16 items-center">
            <ActivityIndicator size="large" color="#6366f1" />
          </View>
        ) : (
          <>
            <ScoreCard
              totalScore={total}
              strengthScore={strength}
              enduranceScore={endurance}
              consistencyScore={consistency}
            />

            <View className="bg-surface rounded-2xl p-4 mb-3">
              <Text className="text-gray-400 text-sm mb-1">Your rank</Text>
              <Text className="text-white text-xl font-semibold">
                Rank #{rank} of {totalUsers || "—"}
              </Text>
            </View>

            <View className="bg-surface rounded-2xl p-4 mb-3">
              <Text className="text-gray-400 text-sm mb-2">Last workout</Text>
              <Text className="text-white text-lg font-medium">
                {lastWorkout?.name ?? "No workouts yet"}
              </Text>
              <Text className="text-gray-400 text-sm mt-1">
                {lastWorkout ? formatTimeAgo(lastWorkout.performedAt) : "—"}
              </Text>
            </View>

            <View className="bg-surface rounded-2xl p-4 mb-3">
              <Text className="text-gray-400 text-sm mb-2">Last run</Text>
              <Text className="text-white text-lg font-medium">
                {lastRun != null
                  ? `${((lastRun.distanceMeters ?? 0) / 1000).toFixed(1)} km`
                  : "No runs synced"}
              </Text>
              <Text className="text-gray-400 text-sm mt-1">
                {lastRun ? formatTimeAgo(lastRun.startDate) : "—"}
              </Text>
            </View>

            <View className="bg-surface rounded-2xl p-4 mb-3">
              <Text className="text-white text-lg">
                🔥 {streakDays} day streak
              </Text>
            </View>

            {!stravaConnected ? (
              <Pressable
                onPress={() =>
                  connectStrava()
                    .then(() => fetchDashboard())
                    .catch(() => undefined)
                }
                disabled={stravaLoading}
                className={`rounded-xl py-4 items-center mb-4 ${stravaLoading ? "bg-indigo-800" : "bg-accent"}`}
              >
                <Text className="text-gray-900 font-semibold text-base">
                  {stravaLoading ? "Connecting…" : "Connect Strava"}
                </Text>
              </Pressable>
            ) : null}
          </>
        )}
      </ScrollView>
    </SafeAreaView>
  );
}
