import { useCallback, useEffect, useState } from 'react';
import { ActivityIndicator, Pressable, StyleSheet, Text, View } from 'react-native';

import { Boton } from '@/components/Boton';
import { obtenerLugares, type Lugar } from '@/features/rondas/api/rondasApi';
import { mensajeDeError } from '@/lib/http';
import { colores } from '@/theme/colores';

type Props = {
  elegido: Lugar | null;
  onElegir: (lugar: Lugar) => void;
  error?: string;
};

/** Lista de lugares aprobados; una vez elegido uno, se pliega y muestra solo ese. */
export function SelectorDeLugar({ elegido, onElegir, error }: Props) {
  const [abierto, setAbierto] = useState(!elegido);
  const [lugares, setLugares] = useState<Lugar[] | null>(null);
  const [errorDeCarga, setErrorDeCarga] = useState<string | null>(null);

  const cargar = useCallback(async () => {
    setErrorDeCarga(null);
    try {
      setLugares(await obtenerLugares());
    } catch (e) {
      setErrorDeCarga(mensajeDeError(e));
    }
  }, []);

  useEffect(() => {
    cargar();
  }, [cargar]);

  return (
    <View style={styles.campo}>
      <Text style={styles.etiqueta}>Lugar</Text>
      {elegido && !abierto ? (
        <View style={styles.elegido}>
          <DatosDeLugar lugar={elegido} />
          <Pressable
            accessibilityRole="button"
            accessibilityLabel="Cambiar lugar"
            hitSlop={12}
            onPress={() => setAbierto(true)}>
            <Text style={styles.cambiar}>Cambiar</Text>
          </Pressable>
        </View>
      ) : errorDeCarga ? (
        <>
          <Text style={styles.error}>{errorDeCarga}</Text>
          <Boton texto="Reintentar" variante="secundario" onPress={cargar} />
        </>
      ) : !lugares ? (
        <ActivityIndicator color={colores.tinta} />
      ) : (
        <View accessibilityRole="radiogroup" accessibilityLabel="Lugar" style={styles.lista}>
          {lugares.map((lugar) => (
            <Pressable
              key={lugar.id}
              accessibilityRole="radio"
              accessibilityLabel={lugar.nombre}
              aria-checked={lugar.id === elegido?.id}
              onPress={() => {
                onElegir(lugar);
                setAbierto(false);
              }}
              style={({ pressed }) => [styles.fila, pressed && styles.presionada]}>
              <DatosDeLugar lugar={lugar} />
            </Pressable>
          ))}
        </View>
      )}
      {error ? <Text style={styles.error}>{error}</Text> : null}
    </View>
  );
}

function DatosDeLugar({ lugar }: { lugar: Lugar }) {
  return (
    <View style={styles.flex}>
      <Text style={styles.nombre}>{lugar.nombre}</Text>
      <Text style={styles.direccion}>{[lugar.direccion, lugar.barrio].filter(Boolean).join(', ')}</Text>
    </View>
  );
}

const styles = StyleSheet.create({
  flex: {
    flex: 1,
  },
  campo: {
    gap: 6,
  },
  etiqueta: {
    color: colores.tinta,
    fontSize: 14,
    fontWeight: '700',
  },
  elegido: {
    flexDirection: 'row',
    alignItems: 'center',
    gap: 12,
    padding: 12,
    borderRadius: 10,
    borderWidth: 2,
    borderColor: colores.tinta,
    backgroundColor: '#FFFFFF',
  },
  lista: {
    borderRadius: 10,
    borderWidth: 2,
    borderColor: colores.tinta,
    backgroundColor: '#FFFFFF',
    overflow: 'hidden',
  },
  fila: {
    flexDirection: 'row',
    padding: 12,
    borderBottomWidth: StyleSheet.hairlineWidth,
    borderBottomColor: colores.tinta,
  },
  presionada: {
    backgroundColor: colores.fondo,
  },
  nombre: {
    color: colores.tinta,
    fontSize: 15,
    fontWeight: '700',
  },
  direccion: {
    color: colores.tinta,
    fontSize: 13,
    opacity: 0.8,
  },
  cambiar: {
    color: colores.verde,
    fontSize: 14,
    fontWeight: '700',
  },
  error: {
    color: colores.rojo,
    fontSize: 13,
    fontWeight: '600',
  },
});
