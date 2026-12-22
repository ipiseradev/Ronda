import { useCallback, useState, type ReactElement } from 'react';
import { ActivityIndicator, FlatList, RefreshControl, StyleSheet, Text, View } from 'react-native';

import { Boton } from '@/components/Boton';
import type { RondaResumen } from '@/features/rondas/api/rondasApi';
import { TicketCard } from '@/features/rondas/components/TicketCard';
import { mensajeDeError } from '@/lib/http';
import { useCargarAlEnfocar } from '@/lib/useCargarAlEnfocar';
import { colores } from '@/theme/colores';

type Props = {
  /** Tiene que ser estable: si cambia, la lista se recarga. */
  obtener: () => Promise<RondaResumen[]>;
  vacio: string;
  encabezado?: ReactElement;
};

/** Lista de rondas con carga, error, vacío y "tirar para actualizar". */
export function ListaDeRondas({ obtener, vacio, encabezado }: Props) {
  const [rondas, setRondas] = useState<RondaResumen[]>([]);
  const [cargando, setCargando] = useState(true);
  const [refrescando, setRefrescando] = useState(false);
  const [error, setError] = useState<string | null>(null);

  // Al volver de otra pantalla actualiza sin tapar la lista: el cupo pudo cambiar.
  const cargar = useCallback(async () => {
    try {
      setRondas(await obtener());
      setError(null);
    } catch (e) {
      setError(mensajeDeError(e));
    } finally {
      setCargando(false);
    }
  }, [obtener]);

  useCargarAlEnfocar(cargar);

  function reintentar() {
    setCargando(true);
    cargar();
  }

  async function refrescar() {
    setRefrescando(true);
    await cargar();
    setRefrescando(false);
  }

  if (cargando) {
    return (
      <View style={styles.centrado}>
        <ActivityIndicator color={colores.tinta} size="large" />
      </View>
    );
  }

  if (error) {
    return (
      <View style={styles.centrado}>
        <Text style={styles.mensaje}>{error}</Text>
        <Boton texto="Reintentar" onPress={reintentar} />
      </View>
    );
  }

  return (
    <FlatList
      data={rondas}
      keyExtractor={(ronda) => ronda.id}
      renderItem={({ item }) => <TicketCard ronda={item} />}
      contentContainerStyle={styles.lista}
      refreshControl={<RefreshControl refreshing={refrescando} onRefresh={refrescar} tintColor={colores.tinta} />}
      ListHeaderComponent={encabezado}
      ListEmptyComponent={
        <View style={styles.centrado}>
          <Text style={styles.mensaje}>{vacio}</Text>
        </View>
      }
    />
  );
}

const styles = StyleSheet.create({
  centrado: {
    flex: 1,
    alignItems: 'center',
    justifyContent: 'center',
    gap: 16,
    padding: 24,
  },
  lista: {
    flexGrow: 1,
    paddingVertical: 12,
  },
  mensaje: {
    color: colores.tinta,
    fontSize: 15,
    textAlign: 'center',
  },
});
