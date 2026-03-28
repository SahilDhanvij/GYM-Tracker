import { useEffect, useState } from "react";
import { Link, useRouter } from "expo-router";
import {
  KeyboardAvoidingView,
  Platform,
  Pressable,
  Text,
  TextInput,
  View,
} from "react-native";
import { SafeAreaView } from "react-native-safe-area-context";
import { useAuthStore } from "../../store/authStore";

export default function LoginScreen() {
  const router = useRouter();
  const token = useAuthStore((s) => s.token);
  const login = useAuthStore((s) => s.login);
  const isLoading = useAuthStore((s) => s.isLoading);
  const [email, setEmail] = useState("");
  const [password, setPassword] = useState("");
  const [submitting, setSubmitting] = useState(false);
  const [error, setError] = useState<string | null>(null);

  useEffect(() => {
    if (token) {
      router.replace("/(tabs)");
    }
  }, [token, router]);

  async function onLogin() {
    setError(null);
    setSubmitting(true);
    try {
      await login(email.trim(), password);
      router.replace("/(tabs)");
    } catch {
      setError("Invalid email or password");
    } finally {
      setSubmitting(false);
    }
  }

  const busy = submitting || isLoading;

  return (
    <SafeAreaView className="flex-1 bg-background">
      <KeyboardAvoidingView
        behavior={Platform.OS === "ios" ? "padding" : undefined}
        className="flex-1 px-6 justify-center"
      >
        <Text className="text-white text-3xl font-bold text-center mb-2 tracking-wider">
          GYM TRACKER
        </Text>
        <Text className="text-gray-400 text-center text-sm mb-10">Hybrid athlete training</Text>

        <TextInput
          className="bg-gray-800 border border-gray-700 rounded-xl px-4 py-3 text-white mb-4"
          placeholder="Email"
          placeholderTextColor="#9ca3af"
          autoCapitalize="none"
          keyboardType="email-address"
          value={email}
          onChangeText={setEmail}
        />
        <TextInput
          className="bg-gray-800 border border-gray-700 rounded-xl px-4 py-3 text-white mb-2"
          placeholder="Password"
          placeholderTextColor="#9ca3af"
          secureTextEntry
          value={password}
          onChangeText={setPassword}
        />
        {error ? <Text className="text-red-400 text-sm mb-4">{error}</Text> : null}

        <Pressable
          onPress={onLogin}
          disabled={busy || !email.trim() || !password}
          className={`rounded-xl py-4 items-center mb-8 ${busy || !email.trim() || !password ? "bg-indigo-800" : "bg-primary"}`}
        >
          <Text className="text-white font-semibold text-base">
            {busy ? "Signing in…" : "Login"}
          </Text>
        </Pressable>

        <View className="flex-row justify-center">
          <Text className="text-gray-400 text-base">Don&apos;t have an account? </Text>
          <Link href="/auth/register" asChild>
            <Pressable>
              <Text className="text-accent text-base font-semibold">Register</Text>
            </Pressable>
          </Link>
        </View>
      </KeyboardAvoidingView>
    </SafeAreaView>
  );
}
