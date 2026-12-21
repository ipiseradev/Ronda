import { Stack } from 'expo-router';

export default function RootLayout() {
  return (
    <Stack>
      <Stack.Screen name="(tabs)" options={{ headerShown: false }} />
      <Stack.Screen name="(auth)" options={{ headerShown: false }} />
      <Stack.Screen name="ronda/[id]/index" options={{ title: 'Ronda' }} />
      <Stack.Screen name="ronda/[id]/chat" options={{ title: 'Chat' }} />
      <Stack.Screen name="reportar" options={{ title: 'Reportar / Bloquear', presentation: 'modal' }} />
    </Stack>
  );
}
