import { Pressable, StyleSheet, Text, View } from 'react-native';

import { colores } from '@/theme/colores';

type Props = {
  etiqueta: string;
  valor: number;
  minimo: number;
  maximo: number;
  paso?: number;
  mostrar?: (valor: number) => string;
  error?: string;
  onCambio: (valor: number) => void;
};

/** Número con botones de menos y más, siempre dentro del rango. */
export function Contador({ etiqueta, valor, minimo, maximo, paso = 1, mostrar = String, error, onCambio }: Props) {
  const boton = (signo: string, nombre: string, nuevo: number) => {
    const deshabilitado = nuevo < minimo || nuevo > maximo;
    return (
      <Pressable
        accessibilityRole="button"
        accessibilityLabel={`${nombre}: ${etiqueta}`}
        accessibilityState={{ disabled: deshabilitado }}
        disabled={deshabilitado}
        onPress={() => onCambio(nuevo)}
        style={[styles.boton, deshabilitado && styles.deshabilitado]}>
        <Text style={styles.signo}>{signo}</Text>
      </Pressable>
    );
  };

  return (
    <View style={styles.campo}>
      <View style={styles.fila}>
        <Text style={styles.etiqueta}>{etiqueta}</Text>
        {boton('−', 'Menos', valor - paso)}
        <Text accessibilityLiveRegion="polite" style={styles.valor}>
          {mostrar(valor)}
        </Text>
        {boton('+', 'Más', valor + paso)}
      </View>
      {error ? <Text style={styles.error}>{error}</Text> : null}
    </View>
  );
}

const styles = StyleSheet.create({
  campo: {
    gap: 6,
  },
  fila: {
    flexDirection: 'row',
    alignItems: 'center',
    gap: 8,
  },
  etiqueta: {
    flex: 1,
    color: colores.tinta,
    fontSize: 14,
    fontWeight: '700',
  },
  boton: {
    width: 44,
    height: 44,
    alignItems: 'center',
    justifyContent: 'center',
    borderRadius: 10,
    borderWidth: 2,
    borderColor: colores.tinta,
    backgroundColor: '#FFFFFF',
  },
  deshabilitado: {
    opacity: 0.35,
  },
  signo: {
    color: colores.tinta,
    fontSize: 22,
    fontWeight: '800',
    lineHeight: 26,
  },
  valor: {
    minWidth: 72,
    color: colores.tinta,
    fontSize: 16,
    fontWeight: '700',
    textAlign: 'center',
  },
  error: {
    color: colores.rojo,
    fontSize: 13,
    fontWeight: '600',
  },
});
