import { Pressable, StyleSheet, Text, View } from 'react-native';

import { colores } from '@/theme/colores';

type Props<T extends string> = {
  etiqueta: string;
  /** Valor → texto, en el orden en que se muestran. */
  opciones: Record<T, string>;
  elegida: T;
  onElegir: (opcion: T) => void;
};

/** Elegir una opción entre pocas. */
export function Opciones<T extends string>({ etiqueta, opciones, elegida, onElegir }: Props<T>) {
  return (
    <View accessibilityRole="radiogroup" accessibilityLabel={etiqueta} style={styles.grupo}>
      {(Object.keys(opciones) as T[]).map((opcion) => {
        const activa = opcion === elegida;
        return (
          <Pressable
            key={opcion}
            accessibilityRole="radio"
            aria-checked={activa}
            onPress={() => onElegir(opcion)}
            style={[styles.opcion, activa && styles.activa]}>
            <Text style={[styles.texto, activa && styles.textoActivo]}>{opciones[opcion]}</Text>
          </Pressable>
        );
      })}
    </View>
  );
}

const styles = StyleSheet.create({
  grupo: {
    flexDirection: 'row',
    flexWrap: 'wrap',
    gap: 8,
  },
  opcion: {
    minHeight: 40,
    justifyContent: 'center',
    paddingHorizontal: 14,
    borderRadius: 20,
    borderWidth: 2,
    borderColor: colores.tinta,
  },
  activa: {
    backgroundColor: colores.tinta,
  },
  texto: {
    color: colores.tinta,
    fontSize: 14,
    fontWeight: '700',
  },
  textoActivo: {
    color: colores.papel,
  },
});
