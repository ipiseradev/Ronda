import { Tabs } from 'expo-router/js-tabs';

// Pantalla inicial del grupo; sin esto se abre la primera por orden alfabético.
export const unstable_settings = { anchor: 'explorar' };

// Barra inferior por defecto. El TabBar propio se agrega cuando se defina el diseño.
export default function TabsLayout() {
  return (
    <Tabs>
      <Tabs.Screen name="explorar" options={{ title: 'Explorar' }} />
      <Tabs.Screen name="mis-rondas" options={{ title: 'Mis rondas' }} />
      <Tabs.Screen name="armar" options={{ title: '+ Armar' }} />
      <Tabs.Screen name="chats" options={{ title: 'Chats' }} />
      <Tabs.Screen name="perfil" options={{ title: 'Perfil' }} />
    </Tabs>
  );
}
