import { SplashScreen, Stack } from 'expo-router';
import { useEffect } from 'react';

import { SesionProvider, useSesion } from '@/features/auth/SesionProvider';

SplashScreen.preventAutoHideAsync();

export default function RootLayout() {
  return (
    <SesionProvider>
      <Navegacion />
    </SesionProvider>
  );
}

function Navegacion() {
  const sesion = useSesion();

  useEffect(() => {
    if (sesion !== 'cargando') SplashScreen.hide();
  }, [sesion]);

  // Hasta saber si hay sesión se ve el splash, para no mostrar el login de paso.
  if (sesion === 'cargando') return null;

  return (
    <Stack>
      <Stack.Screen name="index" options={{ headerShown: false }} />
      <Stack.Protected guard={sesion === 'abierta'} redirectTo="(auth)">
        <Stack.Screen name="(tabs)" options={{ headerShown: false }} />
        <Stack.Screen name="ronda/[id]/index" options={{ title: 'Ronda' }} />
        <Stack.Screen name="ronda/[id]/editar" options={{ title: 'Editar ronda' }} />
        <Stack.Screen name="ronda/[id]/chat" options={{ title: 'Chat' }} />
        <Stack.Screen name="reportar" options={{ title: 'Reportar / Bloquear', presentation: 'modal' }} />
      </Stack.Protected>
      <Stack.Protected guard={sesion === 'cerrada'} redirectTo="(tabs)">
        <Stack.Screen name="(auth)" options={{ headerShown: false }} />
      </Stack.Protected>
    </Stack>
  );
}
