import { StyleSheet, Text, View } from 'react-native';

import { obtenerRondasExplorables } from '@/features/rondas/api/rondasApi';
import { ListaDeRondas } from '@/features/rondas/components/ListaDeRondas';
import { colores } from '@/theme/colores';

export default function ExplorarScreen() {
  return (
    <View style={styles.pantalla}>
      <ListaDeRondas
        obtener={obtenerRondasExplorables}
        vacio="Todavía no hay rondas para mostrar."
        encabezado={<Text style={styles.subtitulo}>Rondas abiertas cerca tuyo</Text>}
      />
    </View>
  );
}

const styles = StyleSheet.create({
  pantalla: {
    flex: 1,
    backgroundColor: colores.fondo,
  },
  subtitulo: {
    color: colores.tinta,
    fontSize: 13,
    opacity: 0.7,
    marginHorizontal: 16,
    marginBottom: 4,
  },
});
