import { Image, StyleSheet, Text, View } from 'react-native';

import { colores } from '@/theme/colores';

type Props = {
  nombre: string;
  fotoUrl: string | null;
};

/** Foto de la persona o, si no tiene, su inicial. El nombre va siempre escrito al lado. */
export function Avatar({ nombre, fotoUrl }: Props) {
  return (
    <View style={styles.circulo} aria-hidden>
      {fotoUrl ? (
        <Image source={{ uri: fotoUrl }} style={styles.foto} />
      ) : (
        <Text style={styles.inicial}>{[...nombre][0]?.toUpperCase()}</Text>
      )}
    </View>
  );
}

const styles = StyleSheet.create({
  circulo: {
    width: 36,
    height: 36,
    borderRadius: 18,
    overflow: 'hidden',
    alignItems: 'center',
    justifyContent: 'center',
    backgroundColor: colores.verde,
  },
  foto: {
    width: '100%',
    height: '100%',
  },
  inicial: {
    color: colores.papel,
    fontSize: 16,
    fontWeight: '800',
  },
});
