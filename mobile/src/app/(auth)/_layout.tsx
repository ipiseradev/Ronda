import { Stack } from 'expo-router';

// Pantalla inicial del grupo; sin esto se abre la primera por orden alfabético.
export const unstable_settings = { anchor: 'login' };

export default function AuthLayout() {
  return <Stack screenOptions={{ headerShown: false }} />;
}
