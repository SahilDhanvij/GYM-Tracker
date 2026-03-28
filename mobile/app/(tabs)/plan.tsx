import { useCallback, useEffect, useState } from "react";
import {
  ActivityIndicator,
  Alert,
  Pressable,
  ScrollView,
  Text,
  TextInput,
  View,
} from "react-native";
import { SafeAreaView } from "react-native-safe-area-context";
import { PlanDay, PlanExercise, TrainingPlan } from "../../services/api";
import { usePlanStore } from "../../store/planStore";

const DAY_NAMES = ["Mon", "Tue", "Wed", "Thu", "Fri", "Sat", "Sun"];
const WEEK_OPTIONS = [1, 2, 4];
const DAYS_OPTIONS = [3, 4, 5, 6];

function cloneDays(days: PlanDay[]): PlanDay[] {
  return days.map((d) => ({
    ...d,
    exercises: d.exercises.map((e) => ({ ...e })),
  }));
}

export default function PlanScreen() {
  const activePlan = usePlanStore((s) => s.activePlan);
  const isLoading = usePlanStore((s) => s.isLoading);
  const fetchPlan = usePlanStore((s) => s.fetchPlan);
  const generatePlan = usePlanStore((s) => s.generatePlan);
  const updatePlan = usePlanStore((s) => s.updatePlan);
  const deletePlan = usePlanStore((s) => s.deletePlan);
  const [weeks, setWeeks] = useState(1);
  const [daysPerWeek, setDaysPerWeek] = useState(4);
  const [editMode, setEditMode] = useState(false);
  const [draft, setDraft] = useState<TrainingPlan | null>(null);

  useEffect(() => {
    fetchPlan().catch(() => undefined);
  }, [fetchPlan]);

  useEffect(() => {
    if (activePlan && editMode) {
      setDraft({ ...activePlan, days: cloneDays(activePlan.days) });
    } else if (!editMode) {
      setDraft(null);
    }
  }, [activePlan, editMode]);

  const displayPlan = editMode && draft ? draft : activePlan;

  const updateExercise = useCallback(
    (dayOfWeek: number, exIndex: number, patch: Partial<PlanExercise>) => {
      setDraft((prev) => {
        if (!prev) return prev;
        const days = prev.days.map((d) => {
          if (d.dayOfWeek !== dayOfWeek) return d;
          const exercises = d.exercises.map((e, j) =>
            j === exIndex ? { ...e, ...patch } : e
          );
          return { ...d, exercises };
        });
        return { ...prev, days };
      });
    },
    []
  );

  async function onGenerate() {
    try {
      await generatePlan(weeks, daysPerWeek);
      setEditMode(false);
    } catch {
      Alert.alert("Error", "Could not generate plan.");
    }
  }

  async function onSaveEdits() {
    if (!draft?.id) return;
    try {
      await updatePlan(draft.id, {
        name: draft.name,
        weeks: draft.weeks,
        days: draft.days,
      });
      setEditMode(false);
    } catch {
      Alert.alert("Error", "Could not update plan.");
    }
  }

  async function onDeleteAndNew() {
    if (!activePlan?.id) {
      await onGenerate();
      return;
    }
    Alert.alert("New plan", "Replace your current plan?", [
      { text: "Cancel", style: "cancel" },
      {
        text: "Generate",
        style: "destructive",
        onPress: async () => {
          try {
            await deletePlan(activePlan.id);
            await generatePlan(weeks, daysPerWeek);
            setEditMode(false);
          } catch {
            Alert.alert("Error", "Could not replace plan.");
          }
        },
      },
    ]);
  }

  return (
    <SafeAreaView className="flex-1 bg-background" edges={["top"]}>
      <ScrollView className="flex-1 px-4 pt-2 pb-8">
        <View className="flex-row items-center justify-between mb-4">
          <Text className="text-white text-2xl font-bold">Training plan</Text>
          {activePlan ? (
            <Pressable
              onPress={() => setEditMode(!editMode)}
              className="px-3 py-2 rounded-xl bg-gray-800 border border-gray-700"
            >
              <Text className="text-accent font-semibold text-sm">
                {editMode ? "Cancel" : "Edit"}
              </Text>
            </Pressable>
          ) : null}
        </View>

        {isLoading && !activePlan ? (
          <View className="py-16 items-center">
            <ActivityIndicator size="large" color="#6366f1" />
          </View>
        ) : null}

        {!activePlan && !isLoading ? (
          <View className="bg-surface rounded-2xl p-4 mb-4">
            <Text className="text-gray-300 text-base mb-4">
              No active plan. Generate one to get started.
            </Text>
            <Text className="text-gray-400 text-sm mb-2">Weeks</Text>
            <View className="flex-row flex-wrap gap-2 mb-4">
              {WEEK_OPTIONS.map((w) => (
                <Pressable
                  key={w}
                  onPress={() => setWeeks(w)}
                  className={`px-4 py-2 rounded-xl border ${weeks === w ? "bg-primary border-primary" : "bg-gray-800 border-gray-700"}`}
                >
                  <Text className="text-white font-medium">{w}</Text>
                </Pressable>
              ))}
            </View>
            <Text className="text-gray-400 text-sm mb-2">Days per week</Text>
            <View className="flex-row flex-wrap gap-2 mb-6">
              {DAYS_OPTIONS.map((d) => (
                <Pressable
                  key={d}
                  onPress={() => setDaysPerWeek(d)}
                  className={`px-4 py-2 rounded-xl border ${daysPerWeek === d ? "bg-primary border-primary" : "bg-gray-800 border-gray-700"}`}
                >
                  <Text className="text-white font-medium">{d}</Text>
                </Pressable>
              ))}
            </View>
            <Pressable
              onPress={onGenerate}
              disabled={isLoading}
              className={`rounded-xl py-4 items-center ${isLoading ? "bg-indigo-800" : "bg-primary"}`}
            >
              <Text className="text-white font-semibold text-base">
                {isLoading ? "Generating…" : "Generate plan"}
              </Text>
            </Pressable>
          </View>
        ) : null}

        {displayPlan ? (
          <>
            <View className="bg-surface rounded-2xl p-4 mb-3">
              <Text className="text-gray-400 text-sm">
                {displayPlan.weeks} week{displayPlan.weeks > 1 ? "s" : ""} · {displayPlan.days.length} days
              </Text>
            </View>

            {displayPlan.days.map((day) => (
              <View key={day.dayOfWeek} className="bg-surface rounded-2xl p-4 mb-3">
                <Text className="text-white text-lg font-semibold mb-1">
                  {DAY_NAMES[day.dayOfWeek] ?? `Day ${day.dayOfWeek}`}
                </Text>
                <Text className="text-accent text-sm mb-3">{day.focus}</Text>
                {day.exercises.map((ex, exIndex) => (
                  <View
                    key={`${ex.name}-${exIndex}`}
                    className={exIndex > 0 ? "border-t border-gray-700 pt-3 mt-3" : ""}
                  >
                    {editMode && draft ? (
                      <>
                        <TextInput
                          className="bg-gray-800 border border-gray-700 rounded-xl px-3 py-2 text-white text-sm mb-2"
                          value={ex.name}
                          onChangeText={(name) =>
                            updateExercise(day.dayOfWeek, exIndex, { name })
                          }
                        />
                        <View className="flex-row gap-2 mb-2">
                          <TextInput
                            className="flex-1 bg-gray-800 border border-gray-700 rounded-xl px-3 py-2 text-white text-sm"
                            keyboardType="number-pad"
                            placeholder="Sets"
                            placeholderTextColor="#6b7280"
                            value={String(ex.sets ?? "")}
                            onChangeText={(t) =>
                              updateExercise(day.dayOfWeek, exIndex, {
                                sets: parseInt(t, 10) || 0,
                              })
                            }
                          />
                          <TextInput
                            className="flex-1 bg-gray-800 border border-gray-700 rounded-xl px-3 py-2 text-white text-sm"
                            keyboardType="number-pad"
                            placeholder="Reps"
                            placeholderTextColor="#6b7280"
                            value={String(ex.reps ?? "")}
                            onChangeText={(t) =>
                              updateExercise(day.dayOfWeek, exIndex, {
                                reps: parseInt(t, 10) || 0,
                              })
                            }
                          />
                        </View>
                        <TextInput
                          className="bg-gray-800 border border-gray-700 rounded-xl px-3 py-2 text-white text-sm"
                          placeholder="Notes"
                          placeholderTextColor="#6b7280"
                          value={ex.notes ?? ""}
                          onChangeText={(notes) =>
                            updateExercise(day.dayOfWeek, exIndex, { notes })
                          }
                        />
                      </>
                    ) : (
                      <>
                        <Text className="text-white text-base font-medium">
                          {ex.name}
                        </Text>
                        {ex.sets != null && ex.reps != null ? (
                          <Text className="text-gray-400 text-sm mt-1">
                            {ex.sets} × {ex.reps}
                          </Text>
                        ) : null}
                        {ex.notes ? (
                          <Text className="text-gray-500 text-sm mt-1">
                            {ex.notes}
                          </Text>
                        ) : null}
                      </>
                    )}
                  </View>
                ))}
              </View>
            ))}

            {editMode ? (
              <Pressable
                onPress={onSaveEdits}
                disabled={isLoading}
                className={`rounded-xl py-4 items-center mb-4 ${isLoading ? "bg-indigo-800" : "bg-primary"}`}
              >
                <Text className="text-white font-semibold text-base">
                  {isLoading ? "Saving…" : "Save changes"}
                </Text>
              </Pressable>
            ) : null}

            <Pressable
              onPress={onDeleteAndNew}
              disabled={isLoading}
              className="rounded-xl py-4 items-center border border-gray-600 mb-8"
            >
              <Text className="text-gray-200 font-semibold text-base">
                Generate new plan
              </Text>
            </Pressable>
          </>
        ) : null}
      </ScrollView>
    </SafeAreaView>
  );
}
