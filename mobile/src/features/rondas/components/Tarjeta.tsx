import type { PropsWithChildren } from 'react';
import { StyleSheet, Text, View } from 'react-native';

import { colores } from '@/theme/colores';

/** Bloque con título de la pantalla de detalle. */
export function Tarjeta({ titulo, children }: PropsWithChildren<{ titulo: string }>) {
  return (
    <View style={styles.tarjeta}>
      <Text accessibilityRole="header" style={styles.titulo}>
        {titulo}
      </Text>
      {children}
    </View>
  );
}

const styles = StyleSheet.create({
  tarjeta: {
    gap: 12,
    padding: 16,
    borderRadius: 14,
    borderWidth: 2,
    borderColor: colores.tinta,
    backgroundColor: colores.papel,
  },
  titulo: {
    color: colores.tinta,
    fontSize: 17,
    fontWeight: '800',
  },
});
