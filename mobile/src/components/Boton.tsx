import { ActivityIndicator, Pressable, StyleSheet, Text } from 'react-native';

import { colores } from '@/theme/colores';

type Props = {
  texto: string;
  onPress: () => void;
  cargando?: boolean;
  variante?: 'principal' | 'secundario' | 'peligro';
};

export function Boton({ texto, onPress, cargando = false, variante = 'principal' }: Props) {
  const colorTexto = variante === 'secundario' ? colores.tinta : colores.papel;
  return (
    <Pressable
      accessibilityRole="button"
      accessibilityLabel={texto}
      accessibilityState={{ disabled: cargando, busy: cargando }}
      disabled={cargando}
      onPress={onPress}
      style={({ pressed }) => [styles.boton, styles[variante], (pressed || cargando) && styles.atenuado]}>
      {cargando ? <ActivityIndicator color={colorTexto} /> : <Text style={[styles.texto, { color: colorTexto }]}>{texto}</Text>}
    </Pressable>
  );
}

const styles = StyleSheet.create({
  boton: {
    minHeight: 50,
    alignItems: 'center',
    justifyContent: 'center',
    paddingHorizontal: 24,
    borderRadius: 10,
    borderWidth: 2,
    borderColor: colores.tinta,
  },
  principal: {
    backgroundColor: colores.verde,
  },
  secundario: {
    backgroundColor: colores.papel,
  },
  peligro: {
    backgroundColor: colores.rojo,
  },
  atenuado: {
    opacity: 0.7,
  },
  texto: {
    fontSize: 16,
    fontWeight: '800',
  },
});
