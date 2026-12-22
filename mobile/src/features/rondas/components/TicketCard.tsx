import { Link } from 'expo-router';
import { Pressable, StyleSheet, Text, View } from 'react-native';

import { formatearInicioBuenosAires } from '@/lib/fechaBuenosAires';
import { colores } from '@/theme/colores';
import type { RondaResumen } from '@/features/rondas/api/rondasApi';

type Props = {
  ronda: RondaResumen;
};

export function TicketCard({ ronda }: Props) {
  const { dia, mes, hora } = formatearInicioBuenosAires(ronda.inicio);
  const lugarTexto = ronda.lugar.barrio
    ? `${ronda.lugar.nombre} · ${ronda.lugar.barrio}`
    : `${ronda.lugar.nombre} · ${ronda.lugar.ciudad}`;

  return (
    <Link href={{ pathname: '/ronda/[id]', params: { id: ronda.id } }} asChild>
      <Pressable style={styles.contenedor}>
        <View style={styles.ticket}>
          <View style={styles.talon}>
            <Text style={styles.talonMes}>{mes}</Text>
            <Text style={styles.talonDia}>{dia}</Text>
            <Text style={styles.talonHora}>{hora}</Text>
          </View>
          <View style={styles.cuerpo}>
            <Text style={styles.estado}>{ronda.estado}</Text>
            <Text style={styles.titulo} numberOfLines={2}>
              {ronda.titulo.toUpperCase()}
            </Text>
            <Text style={styles.lugar} numberOfLines={1}>
              {lugarTexto}
            </Text>
            <View style={styles.pie}>
              <Text style={styles.pieTexto}>{ronda.duracionMin} min</Text>
              <Text style={styles.pieTexto}>
                {ronda.cupoOcupado}/{ronda.cupoMaximo} anotados
              </Text>
            </View>
          </View>
        </View>
        <View style={[styles.muesca, styles.muescaArriba]} />
        <View style={[styles.muesca, styles.muescaAbajo]} />
      </Pressable>
    </Link>
  );
}

const ANCHO_TALON = 72;

const styles = StyleSheet.create({
  contenedor: {
    marginHorizontal: 16,
    marginVertical: 8,
  },
  ticket: {
    flexDirection: 'row',
    backgroundColor: colores.papel,
    borderRadius: 14,
    borderWidth: 2,
    borderColor: colores.tinta,
    overflow: 'hidden',
  },
  talon: {
    width: ANCHO_TALON,
    alignItems: 'center',
    justifyContent: 'center',
    paddingVertical: 14,
    borderRightWidth: 2,
    borderRightColor: colores.tinta,
    borderStyle: 'dashed',
    backgroundColor: colores.verde,
  },
  talonMes: {
    color: colores.papel,
    fontSize: 12,
    fontWeight: '700',
    letterSpacing: 1,
  },
  talonDia: {
    color: colores.papel,
    fontSize: 24,
    fontWeight: '800',
    lineHeight: 28,
  },
  talonHora: {
    color: colores.papel,
    fontSize: 12,
    marginTop: 4,
  },
  cuerpo: {
    flex: 1,
    padding: 14,
    gap: 4,
  },
  estado: {
    color: colores.verde,
    fontSize: 11,
    fontWeight: '700',
    letterSpacing: 1,
  },
  titulo: {
    color: colores.tinta,
    fontSize: 17,
    fontWeight: '800',
  },
  lugar: {
    color: colores.tinta,
    fontSize: 13,
    opacity: 0.75,
  },
  pie: {
    marginTop: 6,
    flexDirection: 'row',
    justifyContent: 'space-between',
  },
  pieTexto: {
    color: colores.acento,
    fontSize: 12,
    fontWeight: '700',
  },
  muesca: {
    position: 'absolute',
    left: ANCHO_TALON - 8,
    width: 16,
    height: 16,
    borderRadius: 8,
    backgroundColor: colores.fondo,
  },
  muescaArriba: {
    top: -8,
  },
  muescaAbajo: {
    bottom: -8,
  },
});
