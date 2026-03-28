import { Text, View } from "react-native";

type ScoreCardProps = {
  totalScore: number;
  strengthScore: number;
  enduranceScore: number;
  consistencyScore: number;
};

function SubBar({
  label,
  value,
  maxVal,
  color,
}: {
  label: string;
  value: number;
  maxVal: number;
  color: string;
}) {
  const pct = maxVal > 0 ? Math.min(100, Math.max(0, (value / maxVal) * 100)) : 0;
  return (
    <View className="mb-3">
      <View className="flex-row justify-between mb-1">
        <Text className="text-gray-300 text-sm">{label}</Text>
        <Text className="text-gray-400 text-sm">{Math.round(value)}</Text>
      </View>
      <View className="h-2 rounded-full bg-gray-800 overflow-hidden">
        <View className="h-full rounded-full" style={{ width: `${pct}%`, backgroundColor: color }} />
      </View>
    </View>
  );
}

export function ScoreCard({
  totalScore,
  strengthScore,
  enduranceScore,
  consistencyScore,
}: ScoreCardProps) {
  const maxVal = Math.max(strengthScore, enduranceScore, consistencyScore, 1);
  return (
    <View className="bg-surface rounded-2xl p-4 mb-3">
      <View className="items-center mb-6">
        <View className="w-36 h-36 rounded-full border-4 border-primary items-center justify-center bg-gray-800/80">
          <Text className="text-gray-400 text-xs uppercase tracking-wide">Hybrid</Text>
          <Text className="text-white text-4xl font-bold">{Math.round(totalScore)}</Text>
        </View>
      </View>
      <SubBar label="Strength" value={strengthScore} maxVal={maxVal} color="#6366f1" />
      <SubBar label="Endurance" value={enduranceScore} maxVal={maxVal} color="#22d3ee" />
      <SubBar label="Consistency" value={consistencyScore} maxVal={maxVal} color="#a78bfa" />
    </View>
  );
}
