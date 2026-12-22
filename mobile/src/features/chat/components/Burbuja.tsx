import { StyleSheet, Text, View } from 'react-native';

import type { Mensaje } from '@/features/chat/api/chatApi';
import { formatearHoraBuenosAires } from '@/lib/fechaBuenosAires';
import { colores } from '@/theme/colores';

type Props = {
  mensaje: Mensaje;
  esMio: boolean;
  mostrarAutor: boolean;
};

export function Burbuja({ mensaje, esMio, mostrarAutor }: Props) {
  return (
    <View style={[styles.burbuja, esMio ? styles.mia : styles.ajena]}>
      {mostrarAutor && !esMio ? <Text style={styles.autor}>{mensaje.autor.nombreVisible}</Text> : null}
      <Text selectable style={[styles.texto, esMio && styles.textoMio]}>
        {mensaje.contenido}
      </Text>
      <Text style={[styles.hora, esMio && styles.textoMio]}>{formatearHoraBuenosAires(mensaje.creadoEn)}</Text>
    </View>
  );
}

const styles = StyleSheet.create({
  burbuja: {
    maxWidth: '82%',
    paddingHorizontal: 12,
    paddingVertical: 8,
    borderRadius: 14,
    borderWidth: 2,
    borderColor: colores.tinta,
  },
  mia: {
    alignSelf: 'flex-end',
    backgroundColor: colores.verde,
  },
  ajena: {
    alignSelf: 'flex-start',
    backgroundColor: colores.papel,
  },
  autor: {
    color: colores.verde,
    fontSize: 13,
    fontWeight: '800',
  },
  texto: {
    color: colores.tinta,
    fontSize: 15,
    lineHeight: 20,
  },
  hora: {
    alignSelf: 'flex-end',
    color: colores.tinta,
    fontSize: 11,
  },
  textoMio: {
    color: colores.papel,
  },
});
