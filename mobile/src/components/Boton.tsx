import { ActivityIndicator, Pressable, StyleSheet, Text } from 'react-native';

import { colores } from '@/theme/colores';

type Props = {
  texto: string;
  onPress: () => void;
  cargando?: boolean;
};

export function Boton({ texto, onPress, cargando = false }: Props) {
  return (
    <Pressable
      accessibilityRole="button"
      accessibilityLabel={texto}
      accessibilityState={{ disabled: cargando, busy: cargando }}
      disabled={cargando}
      onPress={onPress}
      style={({ pressed }) => [styles.boton, (pressed || cargando) && styles.atenuado]}>
      {cargando ? <ActivityIndicator color={colores.papel} /> : <Text style={styles.texto}>{texto}</Text>}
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
    backgroundColor: colores.verde,
  },
  atenuado: {
    opacity: 0.7,
  },
  texto: {
    color: colores.papel,
    fontSize: 16,
    fontWeight: '800',
  },
});
