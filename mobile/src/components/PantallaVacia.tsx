import type { ReactNode } from 'react';
import { Text, View } from 'react-native';

/** Marcador temporal para pantallas sin implementar. Sin estilos de diseño a propósito. */
export function PantallaVacia({ titulo, children }: { titulo: string; children?: ReactNode }) {
  return (
    <View style={{ flex: 1, alignItems: 'center', justifyContent: 'center', gap: 12 }}>
      <Text>{titulo}</Text>
      {children}
    </View>
  );
}
