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

export default function RegisterScreen() {
  const router = useRouter();
  const token = useAuthStore((s) => s.token);
  const register = useAuthStore((s) => s.register);
  const isLoading = useAuthStore((s) => s.isLoading);
  const [email, setEmail] = useState("");
  const [username, setUsername] = useState("");
  const [password, setPassword] = useState("");
  const [submitting, setSubmitting] = useState(false);
  const [error, setError] = useState<string | null>(null);

  useEffect(() => {
    if (token) {
      router.replace("/(tabs)");
    }
  }, [token, router]);

  async function onRegister() {
    setError(null);
    setSubmitting(true);
    try {
      await register(email.trim(), username.trim(), password);
      router.replace("/(tabs)");
    } catch {
      setError("Could not create account. Try a different email or username.");
    } finally {
      setSubmitting(false);
    }
  }

  const busy = submitting || isLoading;
  const valid = email.trim() && username.trim() && password.length >= 6;

  return (
    <SafeAreaView className="flex-1 bg-background">
      <KeyboardAvoidingView
        behavior={Platform.OS === "ios" ? "padding" : undefined}
        className="flex-1 px-6 justify-center"
      >
        <Text className="text-white text-3xl font-bold text-center mb-2 tracking-wider">
          GYM TRACKER
        </Text>
        <Text className="text-gray-400 text-center text-sm mb-10">Create your account</Text>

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
          className="bg-gray-800 border border-gray-700 rounded-xl px-4 py-3 text-white mb-4"
          placeholder="Username"
          placeholderTextColor="#9ca3af"
          autoCapitalize="none"
          value={username}
          onChangeText={setUsername}
        />
        <TextInput
          className="bg-gray-800 border border-gray-700 rounded-xl px-4 py-3 text-white mb-2"
          placeholder="Password (min 6 characters)"
          placeholderTextColor="#9ca3af"
          secureTextEntry
          value={password}
          onChangeText={setPassword}
        />
        {error ? <Text className="text-red-400 text-sm mb-4">{error}</Text> : null}

        <Pressable
          onPress={onRegister}
          disabled={busy || !valid}
          className={`rounded-xl py-4 items-center mb-8 ${busy || !valid ? "bg-indigo-800" : "bg-primary"}`}
        >
          <Text className="text-white font-semibold text-base">
            {busy ? "Creating account…" : "Register"}
          </Text>
        </Pressable>

        <View className="flex-row justify-center">
          <Text className="text-gray-400 text-base">Already have an account? </Text>
          <Link href="/auth/login" asChild>
            <Pressable>
              <Text className="text-accent text-base font-semibold">Login</Text>
            </Pressable>
          </Link>
        </View>
      </KeyboardAvoidingView>
    </SafeAreaView>
  );
}
