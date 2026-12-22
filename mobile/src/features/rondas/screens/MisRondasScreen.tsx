import { useState } from 'react';
import { StyleSheet, View } from 'react-native';

import { Opciones } from '@/components/Opciones';
import { obtenerMisRondas, type TipoMisRondas } from '@/features/rondas/api/rondasApi';
import { ListaDeRondas } from '@/features/rondas/components/ListaDeRondas';
import { colores } from '@/theme/colores';

const TIPOS: Record<TipoMisRondas, string> = {
  proximas: 'Próximas',
  organizadas: 'Organizo',
  pasadas: 'Pasadas',
};

const VACIO: Record<TipoMisRondas, string> = {
  proximas: 'No tenés rondas próximas. Buscá una en Explorar.',
  organizadas: 'Todavía no organizaste ninguna. Empezá en Armar.',
  pasadas: 'Todavía no fuiste a ninguna ronda.',
};

const OBTENER: Record<TipoMisRondas, () => ReturnType<typeof obtenerMisRondas>> = {
  proximas: () => obtenerMisRondas('proximas'),
  organizadas: () => obtenerMisRondas('organizadas'),
  pasadas: () => obtenerMisRondas('pasadas'),
};

export default function MisRondasScreen() {
  const [tipo, setTipo] = useState<TipoMisRondas>('proximas');
  return (
    <View style={styles.pantalla}>
      <View style={styles.filtro}>
        <Opciones etiqueta="Qué rondas ver" opciones={TIPOS} elegida={tipo} onElegir={setTipo} />
      </View>
      {/* Con key, cada tipo arranca de cero: no se ven las rondas de otro mientras carga. */}
      <ListaDeRondas key={tipo} obtener={OBTENER[tipo]} vacio={VACIO[tipo]} />
    </View>
  );
}

const styles = StyleSheet.create({
  pantalla: {
    flex: 1,
    backgroundColor: colores.fondo,
  },
  filtro: {
    paddingHorizontal: 16,
    paddingTop: 12,
  },
});
