import { useCallback, useEffect, useMemo, useRef, useState } from "react";
import {
  Alert,
  KeyboardAvoidingView,
  Platform,
  Pressable,
  ScrollView,
  Text,
  TextInput,
  View,
} from "react-native";
import { SafeAreaView } from "react-native-safe-area-context";
import { ExerciseInput, ExerciseRowData } from "../../components/ExerciseInput";
import { useWorkoutStore } from "../../store/workoutStore";

function emptyRow(): ExerciseRowData {
  return { name: "", sets: "", reps: "", weightKg: "" };
}

export default function LogWorkoutScreen() {
  const logWorkout = useWorkoutStore((s) => s.logWorkout);
  const fetchSuggestions = useWorkoutStore((s) => s.fetchSuggestions);
  const suggestions = useWorkoutStore((s) => s.suggestions);
  const isLogging = useWorkoutStore((s) => s.isLogging);
  const [workoutName, setWorkoutName] = useState("");
  const [rows, setRows] = useState<ExerciseRowData[]>([emptyRow()]);
  const debounceRef = useRef<ReturnType<typeof setTimeout> | null>(null);
  const [activeRowIndex, setActiveRowIndex] = useState(0);

  const debouncedFetch = useCallback(
    (q: string) => {
      if (debounceRef.current) clearTimeout(debounceRef.current);
      debounceRef.current = setTimeout(() => {
        fetchSuggestions(q).catch(() => undefined);
      }, 280);
    },
    [fetchSuggestions]
  );

  useEffect(() => {
    return () => {
      if (debounceRef.current) clearTimeout(debounceRef.current);
    };
  }, []);

  const onNameFocusForRow = useCallback(
    (index: number, name: string) => {
      setActiveRowIndex(index);
      debouncedFetch(name);
    },
    [debouncedFetch]
  );

  const suggestionsForRow = useMemo(() => {
    const row = rows[activeRowIndex];
    const q = (row?.name ?? "").trim().toLowerCase();
    if (!q) return suggestions;
    return suggestions.filter((s) => s.toLowerCase().includes(q));
  }, [suggestions, rows, activeRowIndex]);

  function updateRow(i: number, next: ExerciseRowData) {
    setRows((prev) => {
      const prevName = prev[i]?.name;
      const copy = [...prev];
      copy[i] = next;
      if (next.name !== prevName) {
        debouncedFetch(next.name);
      }
      return copy;
    });
  }

  function addRow() {
    setRows((prev) => [...prev, emptyRow()]);
  }

  function removeRow(i: number) {
    setRows((prev) => (prev.length <= 1 ? prev : prev.filter((_, j) => j !== i)));
  }

  async function onSave() {
    const name = workoutName.trim() || "Workout";
    const exercises = rows
      .map((r) => ({
        name: r.name.trim(),
        sets: parseInt(r.sets, 10) || 0,
        reps: parseInt(r.reps, 10) || 0,
        weightKg: parseFloat(r.weightKg.replace(",", ".")) || 0,
      }))
      .filter((e) => e.name.length > 0);

    if (exercises.length === 0) {
      Alert.alert("Add exercises", "Enter at least one exercise name.");
      return;
    }

    try {
      await logWorkout({ name, exercises });
      Alert.alert("Saved", "Workout logged.");
      setWorkoutName("");
      setRows([emptyRow()]);
    } catch {
      Alert.alert("Error", "Could not save workout.");
    }
  }

  return (
    <SafeAreaView className="flex-1 bg-background" edges={["top"]}>
      <KeyboardAvoidingView
        behavior={Platform.OS === "ios" ? "padding" : undefined}
        className="flex-1"
      >
        <ScrollView
          className="flex-1 px-4 pt-2 pb-8"
          keyboardShouldPersistTaps="handled"
        >
          <Text className="text-white text-2xl font-bold mb-4">Log workout</Text>

          <TextInput
            className="bg-gray-800 border border-gray-700 rounded-xl px-4 py-3 text-white mb-4"
            placeholder="Push Day, Pull Day…"
            placeholderTextColor="#9ca3af"
            value={workoutName}
            onChangeText={setWorkoutName}
          />

          {rows.map((row, i) => (
            <ExerciseInput
              key={i}
              exercise={row}
              onChange={(next) => updateRow(i, next)}
              onRemove={() => removeRow(i)}
              suggestions={activeRowIndex === i ? suggestionsForRow : []}
              onFocusName={() => onNameFocusForRow(i, row.name)}
            />
          ))}

          <Pressable
            onPress={addRow}
            className="rounded-xl py-3 items-center border border-gray-600 mb-4"
          >
            <Text className="text-accent font-semibold text-base">Add exercise</Text>
          </Pressable>

          <Pressable
            onPress={onSave}
            disabled={isLogging}
            className={`rounded-xl py-4 items-center mb-8 ${isLogging ? "bg-indigo-800" : "bg-primary"}`}
          >
            <Text className="text-white font-semibold text-base">
              {isLogging ? "Saving…" : "Save workout"}
            </Text>
          </Pressable>
        </ScrollView>
      </KeyboardAvoidingView>
    </SafeAreaView>
  );
}
