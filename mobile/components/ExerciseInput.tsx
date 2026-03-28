import { useState } from "react";
import { Ionicons } from "@expo/vector-icons";
import { Pressable, ScrollView, Text, TextInput, View } from "react-native";

export type ExerciseRowData = {
  name: string;
  sets: string;
  reps: string;
  weightKg: string;
};

type ExerciseInputProps = {
  exercise: ExerciseRowData;
  onChange: (next: ExerciseRowData) => void;
  onRemove: () => void;
  suggestions: string[];
  onFocusName?: () => void;
};

export function ExerciseInput({
  exercise,
  onChange,
  onRemove,
  suggestions,
  onFocusName,
}: ExerciseInputProps) {
  const [showSuggestions, setShowSuggestions] = useState(false);

  return (
    <View className="mb-3">
      <View className="flex-row items-start gap-2">
        <View className="flex-1 min-w-0">
          <TextInput
            className="bg-gray-800 border border-gray-700 rounded-xl px-3 py-2 text-white text-sm"
            placeholder="Exercise"
            placeholderTextColor="#9ca3af"
            value={exercise.name}
            onChangeText={(name) => onChange({ ...exercise, name })}
            onFocus={() => {
              setShowSuggestions(true);
              onFocusName?.();
            }}
            onBlur={() => setTimeout(() => setShowSuggestions(false), 200)}
          />
          {showSuggestions && suggestions.length > 0 ? (
            <View className="mt-1 max-h-32 rounded-xl border border-gray-700 bg-gray-900 overflow-hidden">
              <ScrollView keyboardShouldPersistTaps="handled" nestedScrollEnabled>
                {suggestions.map((s) => (
                  <Pressable
                    key={s}
                    onPress={() => {
                      onChange({ ...exercise, name: s });
                      setShowSuggestions(false);
                    }}
                    className="px-3 py-2 border-b border-gray-800"
                  >
                    <Text className="text-gray-200 text-sm">{s}</Text>
                  </Pressable>
                ))}
              </ScrollView>
            </View>
          ) : null}
        </View>
        <TextInput
          className="w-14 bg-gray-800 border border-gray-700 rounded-xl px-2 py-2 text-white text-sm text-center"
          placeholder="S"
          placeholderTextColor="#6b7280"
          keyboardType="number-pad"
          value={exercise.sets}
          onChangeText={(sets) => onChange({ ...exercise, sets })}
        />
        <TextInput
          className="w-14 bg-gray-800 border border-gray-700 rounded-xl px-2 py-2 text-white text-sm text-center"
          placeholder="R"
          placeholderTextColor="#6b7280"
          keyboardType="number-pad"
          value={exercise.reps}
          onChangeText={(reps) => onChange({ ...exercise, reps })}
        />
        <TextInput
          className="w-16 bg-gray-800 border border-gray-700 rounded-xl px-2 py-2 text-white text-sm text-center"
          placeholder="kg"
          placeholderTextColor="#6b7280"
          keyboardType="decimal-pad"
          value={exercise.weightKg}
          onChangeText={(weightKg) => onChange({ ...exercise, weightKg })}
        />
        <Pressable
          onPress={onRemove}
          className="w-10 h-10 items-center justify-center rounded-xl bg-gray-800 border border-gray-700"
          hitSlop={8}
        >
          <Ionicons name="close" size={20} color="#f87171" />
        </Pressable>
      </View>
    </View>
  );
}
