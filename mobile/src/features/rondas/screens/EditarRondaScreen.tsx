import { router, useLocalSearchParams } from 'expo-router';
import { useCallback, useEffect, useState } from 'react';
import { ActivityIndicator, StyleSheet, Text, View } from 'react-native';

import { Boton } from '@/components/Boton';
import { editarRonda, obtenerRonda, type RondaDetalle } from '@/features/rondas/api/rondasApi';
import { FormularioRonda } from '@/features/rondas/components/FormularioRonda';
import { mensajeDeError } from '@/lib/http';
import { colores } from '@/theme/colores';

export default function EditarRondaScreen() {
  const { id } = useLocalSearchParams<{ id: string }>();
  const [ronda, setRonda] = useState<RondaDetalle | null>(null);
  const [error, setError] = useState<string | null>(null);

  // Una sola carga: recargar al volver pisaría lo que se está escribiendo.
  const cargar = useCallback(async () => {
    setError(null);
    try {
      const datos = await obtenerRonda(id);
      if (datos.soyOrganizador) setRonda(datos);
      else setError('Solo quien organiza puede editar la ronda.');
    } catch (e) {
      setError(mensajeDeError(e));
    }
  }, [id]);

  useEffect(() => {
    cargar();
  }, [cargar]);

  if (!ronda) {
    return (
      <View style={styles.centrado}>
        {error ? (
          <>
            <Text style={styles.error}>{error}</Text>
            <Boton texto="Reintentar" onPress={cargar} />
          </>
        ) : (
          <ActivityIndicator color={colores.tinta} size="large" />
        )}
      </View>
    );
  }

  return (
    <FormularioRonda
      ronda={ronda}
      textoBoton="Guardar cambios"
      onEnviar={async (datos) => {
        await editarRonda(id, datos);
        // El detalle se actualiza al recibir el foco.
        if (router.canGoBack()) router.back();
        else router.replace({ pathname: '/ronda/[id]', params: { id } });
      }}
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
    backgroundColor: colores.fondo,
  },
  error: {
    color: colores.tinta,
    fontSize: 16,
    textAlign: 'center',
  },
});
