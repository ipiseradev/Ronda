import { Link } from 'expo-router';
import { useCallback, useState } from 'react';
import { ActivityIndicator, FlatList, Pressable, RefreshControl, StyleSheet, Text, View } from 'react-native';

import { Boton } from '@/components/Boton';
import { obtenerChats, type ChatResumen, type Mensaje } from '@/features/chat/api/chatApi';
import { useTiempoReal } from '@/features/chat/tiempoReal';
import { formatearMomento } from '@/lib/fechaBuenosAires';
import { mensajeDeError } from '@/lib/http';
import { usuarioActualId } from '@/lib/sesion';
import { useCargarAlEnfocar } from '@/lib/useCargarAlEnfocar';
import { colores } from '@/theme/colores';

export default function ChatsScreen() {
  const [chats, setChats] = useState<ChatResumen[] | null>(null);
  const [error, setError] = useState<string | null>(null);
  const [refrescando, setRefrescando] = useState(false);

  const cargar = useCallback(async () => {
    try {
      setChats(conMensajesPrimero(await obtenerChats()));
      setError(null);
    } catch (e) {
      setError(mensajeDeError(e));
    }
  }, []);

  useCargarAlEnfocar(cargar);
  useTiempoReal({ alRecibir, alConectar: cargar });

  /** Actualiza el último mensaje y sube el chat arriba de todo. */
  function alRecibir(mensaje: Mensaje) {
    const chat = chats?.find((c) => c.rondaId === mensaje.rondaId);
    if (!chat) {
      cargar(); // Una ronda a la que me anoté después de cargar la lista.
      return;
    }
    setChats((actuales) => [
      { ...chat, ultimoMensaje: mensaje },
      ...(actuales ?? []).filter((c) => c.rondaId !== mensaje.rondaId),
    ]);
  }

  async function refrescar() {
    setRefrescando(true);
    await cargar();
    setRefrescando(false);
  }

  if (!chats) {
    return (
      <View style={[styles.pantalla, styles.centrado]}>
        {error ? (
          <>
            <Text style={styles.mensaje}>{error}</Text>
            <Boton texto="Reintentar" onPress={cargar} />
          </>
        ) : (
          <ActivityIndicator color={colores.tinta} size="large" />
        )}
      </View>
    );
  }

  return (
    <FlatList
      style={styles.pantalla}
      contentContainerStyle={styles.lista}
      data={chats}
      keyExtractor={(chat) => chat.rondaId}
      renderItem={({ item }) => <FilaDeChat chat={item} />}
      refreshControl={<RefreshControl refreshing={refrescando} onRefresh={refrescar} tintColor={colores.tinta} />}
      ListHeaderComponent={error ? <Text style={styles.error}>{error}</Text> : undefined}
      ListEmptyComponent={
        <View style={styles.centrado}>
          <Text style={styles.mensaje}>Cuando te anotes a una ronda, su chat aparece acá.</Text>
        </View>
      }
    />
  );
}

/**
 * El backend ordena los chats vacíos por el inicio de la ronda, que suele ser futuro, y
 * quedarían arriba de los que tienen actividad. Dentro de cada grupo respeta su orden.
 */
function conMensajesPrimero(chats: ChatResumen[]): ChatResumen[] {
  return [...chats.filter((c) => c.ultimoMensaje), ...chats.filter((c) => !c.ultimoMensaje)];
}

function FilaDeChat({ chat }: { chat: ChatResumen }) {
  const ultimo = chat.ultimoMensaje;
  const autor = ultimo?.autor.id === usuarioActualId() ? 'Vos' : ultimo?.autor.nombreVisible;
  return (
    <Link href={{ pathname: '/ronda/[id]/chat', params: { id: chat.rondaId } }} asChild>
      <Pressable style={styles.fila}>
        <View style={styles.encabezado}>
          <Text style={styles.titulo} numberOfLines={1}>
            {chat.titulo}
          </Text>
          {ultimo ? <Text style={styles.detalle}>{formatearMomento(ultimo.creadoEn)}</Text> : null}
        </View>
        <Text style={styles.texto} numberOfLines={1}>
          {ultimo ? `${autor}: ${ultimo.contenido}` : 'Todavía no hay mensajes.'}
        </Text>
        {chat.estadoRonda === 'CANCELADA' ? <Text style={styles.detalle}>Ronda cancelada</Text> : null}
        {!chat.abierto ? <Text style={styles.detalle}>Chat cerrado</Text> : null}
      </Pressable>
    </Link>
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
    gap: 16,
    padding: 24,
  },
  lista: {
    flexGrow: 1,
    padding: 16,
    gap: 12,
  },
  fila: {
    gap: 4,
    padding: 14,
    borderRadius: 14,
    borderWidth: 2,
    borderColor: colores.tinta,
    backgroundColor: colores.papel,
  },
  encabezado: {
    flexDirection: 'row',
    alignItems: 'baseline',
    gap: 8,
  },
  titulo: {
    flex: 1,
    color: colores.tinta,
    fontSize: 16,
    fontWeight: '800',
  },
  texto: {
    color: colores.tinta,
    fontSize: 14,
  },
  detalle: {
    color: colores.tinta,
    fontSize: 12,
    opacity: 0.8,
  },
  mensaje: {
    color: colores.tinta,
    fontSize: 15,
    textAlign: 'center',
  },
  error: {
    color: colores.rojo,
    fontSize: 14,
    fontWeight: '700',
    textAlign: 'center',
  },
});
