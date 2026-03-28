import { useCallback, useEffect, useState } from "react";
import {
  ActivityIndicator,
  FlatList,
  RefreshControl,
  Text,
  View,
} from "react-native";
import { SafeAreaView } from "react-native-safe-area-context";
import {
  leaderboard as leaderboardApi,
  LeaderboardEntry,
} from "../../services/api";

type Row = LeaderboardEntry & { key: string };

export default function LeaderboardScreen() {
  const [entries, setEntries] = useState<LeaderboardEntry[]>([]);
  const [myRank, setMyRank] = useState(0);
  const [myScore, setMyScore] = useState(0);
  const [loading, setLoading] = useState(true);
  const [refreshing, setRefreshing] = useState(false);

  const load = useCallback(async () => {
    const data = await leaderboardApi.get();
    setEntries(data.entries);
    setMyRank(data.userRank);
    setMyScore(data.userScore);
  }, []);

  useEffect(() => {
    let cancelled = false;
    setLoading(true);
    load()
      .catch(() => undefined)
      .finally(() => {
        if (!cancelled) setLoading(false);
      });
    return () => {
      cancelled = true;
    };
  }, [load]);

  const onRefresh = useCallback(async () => {
    setRefreshing(true);
    try {
      await load();
    } finally {
      setRefreshing(false);
    }
  }, [load]);

  const data: Row[] = entries.map((e, i) => ({
    ...e,
    key: `${e.username}-${i}`,
  }));

  function rowStyle(rank: number) {
    if (rank === 1) return "border-2 border-yellow-500/80 bg-yellow-500/10";
    if (rank === 2) return "border-2 border-gray-400/80 bg-gray-400/10";
    if (rank === 3) return "border-2 border-amber-700/80 bg-amber-700/10";
    return "border border-gray-700";
  }

  return (
    <SafeAreaView className="flex-1 bg-background" edges={["top"]}>
      <View className="flex-1 px-4 pt-2">
        <Text className="text-white text-2xl font-bold mb-4">Leaderboard</Text>

        <View className="bg-surface rounded-2xl p-4 mb-3 border border-primary/40">
          <Text className="text-gray-400 text-sm mb-1">You</Text>
          <Text className="text-white text-xl font-semibold">
            {myRank > 0
              ? `Rank #${myRank} · ${Math.round(myScore)} pts`
              : loading
                ? "Loading…"
                : "Not ranked yet"}
          </Text>
        </View>

        {loading && entries.length === 0 ? (
          <View className="py-16 items-center">
            <ActivityIndicator size="large" color="#6366f1" />
          </View>
        ) : (
          <FlatList
            data={data}
            keyExtractor={(item) => item.key}
            refreshControl={
              <RefreshControl refreshing={refreshing} onRefresh={onRefresh} tintColor="#6366f1" />
            }
            contentContainerStyle={{ paddingBottom: 32 }}
            renderItem={({ item }) => (
              <View className={`rounded-2xl p-4 mb-3 ${rowStyle(item.rank)}`}>
                <View className="flex-row items-center justify-between">
                  <Text className="text-accent text-lg font-bold w-10">#{item.rank}</Text>
                  <Text className="text-white text-base font-medium flex-1" numberOfLines={1}>
                    {item.username}
                  </Text>
                  <Text className="text-gray-200 text-base font-semibold">
                    {Math.round(item.totalScore)}
                  </Text>
                </View>
              </View>
            )}
            ListEmptyComponent={
              <Text className="text-gray-400 text-center py-8">No entries yet.</Text>
            }
          />
        )}
      </View>
    </SafeAreaView>
  );
}
