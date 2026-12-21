import { Tabs } from 'expo-router/js-tabs';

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
