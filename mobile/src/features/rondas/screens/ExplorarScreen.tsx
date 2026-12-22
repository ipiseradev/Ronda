import { useCallback, useState } from 'react';
import { ActivityIndicator, FlatList, Pressable, RefreshControl, StyleSheet, Text, View } from 'react-native';

import { obtenerRondasExplorables, type RondaResumen } from '@/features/rondas/api/rondasApi';
import { TicketCard } from '@/features/rondas/components/TicketCard';
import { useCargarAlEnfocar } from '@/lib/useCargarAlEnfocar';
import { colores } from '@/theme/colores';

export default function ExplorarScreen() {
  const [rondas, setRondas] = useState<RondaResumen[]>([]);
  const [cargando, setCargando] = useState(true);
  const [refrescando, setRefrescando] = useState(false);
  const [error, setError] = useState<string | null>(null);

  // Al volver del detalle actualiza sin tapar la lista: el cupo pudo cambiar.
  const cargar = useCallback(async () => {
    try {
      setError(null);
      const datos = await obtenerRondasExplorables();
      setRondas(datos);
    } catch {
      setError('No pudimos cargar las rondas. Revisá tu conexión e intentá de nuevo.');
    } finally {
      setCargando(false);
    }
  }, []);

  useCargarAlEnfocar(cargar);

  const onReintentar = useCallback(() => {
    setCargando(true);
    cargar();
  }, [cargar]);

  const onRefrescar = useCallback(async () => {
    setRefrescando(true);
    await cargar();
    setRefrescando(false);
  }, [cargar]);

  if (cargando) {
    return (
      <View style={[styles.pantalla, styles.centrado]}>
        <ActivityIndicator color={colores.tinta} size="large" />
      </View>
    );
  }

  if (error) {
    return (
      <View style={[styles.pantalla, styles.centrado]}>
        <Text style={styles.error}>{error}</Text>
        <Pressable style={styles.botonReintentar} onPress={onReintentar}>
          <Text style={styles.botonReintentarTexto}>Reintentar</Text>
        </Pressable>
      </View>
    );
  }

  return (
    <View style={styles.pantalla}>
      <FlatList
        data={rondas}
        keyExtractor={(item) => item.id}
        renderItem={({ item }) => <TicketCard ronda={item} />}
        contentContainerStyle={styles.lista}
        refreshControl={
          <RefreshControl refreshing={refrescando} onRefresh={onRefrescar} tintColor={colores.tinta} />
        }
        ListHeaderComponent={<Text style={styles.subtitulo}>Rondas abiertas cerca tuyo</Text>}
        ListEmptyComponent={
          <View style={styles.centrado}>
            <Text style={styles.vacio}>Todavía no hay rondas para mostrar.</Text>
          </View>
        }
      />
    </View>
  );
}

const styles = StyleSheet.create({
  pantalla: {
    flex: 1,
    backgroundColor: colores.fondo,
  },
  centrado: {
    flex: 1,
    alignItems: 'center',
    justifyContent: 'center',
    padding: 24,
  },
  lista: {
    paddingVertical: 12,
    flexGrow: 1,
  },
  subtitulo: {
    color: colores.tinta,
    fontSize: 13,
    opacity: 0.7,
    marginHorizontal: 16,
    marginBottom: 4,
  },
  error: {
    color: colores.rojo,
    fontSize: 15,
    textAlign: 'center',
    marginBottom: 16,
  },
  botonReintentar: {
    backgroundColor: colores.acento,
    paddingHorizontal: 20,
    paddingVertical: 10,
    borderRadius: 10,
  },
  botonReintentarTexto: {
    color: colores.tinta,
    fontWeight: '800',
    fontSize: 14,
  },
  vacio: {
    color: colores.tinta,
    fontSize: 15,
    textAlign: 'center',
    opacity: 0.8,
  },
});
