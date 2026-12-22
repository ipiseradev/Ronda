import { Stack, useLocalSearchParams } from 'expo-router';
import { useCallback, useRef, useState } from 'react';
import {
  ActivityIndicator,
  FlatList,
  KeyboardAvoidingView,
  Platform,
  Pressable,
  StyleSheet,
  Text,
  TextInput,
  View,
} from 'react-native';
import { SafeAreaView } from 'react-native-safe-area-context';

import { Boton } from '@/components/Boton';
import { enviarMensaje, MENSAJES_POR_PAGINA, obtenerMensajes, type Mensaje } from '@/features/chat/api/chatApi';
import { Burbuja } from '@/features/chat/components/Burbuja';
import { unirMensajes } from '@/features/chat/mensajes';
import { useTiempoReal } from '@/features/chat/tiempoReal';
import { obtenerRonda } from '@/features/rondas/api/rondasApi';
import { formatearDia } from '@/lib/fechaBuenosAires';
import { ApiError, mensajeDeError } from '@/lib/http';
import { usuarioActualId } from '@/lib/sesion';
import { useCargarAlEnfocar } from '@/lib/useCargarAlEnfocar';
import { colores } from '@/theme/colores';

type Sala = { titulo: string; cierraEn: number };

export default function ChatRondaScreen() {
  const { id } = useLocalSearchParams<{ id: string }>();
  const [sala, setSala] = useState<Sala | null>(null);
  const [mensajes, setMensajes] = useState<Mensaje[]>([]);
  const [hayMas, setHayMas] = useState(false);
  const [errorDeCarga, setErrorDeCarga] = useState<string | null>(null);
  const [texto, setTexto] = useState('');
  const [enviando, setEnviando] = useState(false);
  const [errorDeEnvio, setErrorDeEnvio] = useState<string | null>(null);
  const [cerrado, setCerrado] = useState(false);
  const cargandoViejos = useRef(false);
  const ids = useRef(new Set<string>());

  const mostrar = useCallback((nuevos: Mensaje[], reemplazar = false) => {
    if (reemplazar) ids.current.clear();
    nuevos.forEach((mensaje) => ids.current.add(mensaje.id));
    setMensajes((actuales) => unirMensajes(reemplazar ? [] : actuales, nuevos));
  }, []);

  const cargar = useCallback(async () => {
    try {
      const [pagina, ronda] = await Promise.all([obtenerMensajes(id), obtenerRonda(id)]);
      const llena = pagina.length === MENSAJES_POR_PAGINA;
      // Si tras una desconexión larga la página no toca lo que ya había, quedaría un hueco: se empieza de nuevo.
      const continua = pagina.some((mensaje) => ids.current.has(mensaje.id));
      if (llena && !continua) {
        mostrar(pagina, true);
        setHayMas(true);
      } else {
        mostrar(pagina);
      }
      const cierraEn = new Date(ronda.chatCierraEn).getTime();
      setSala({ titulo: ronda.titulo, cierraEn });
      setCerrado(cierraEn <= Date.now());
      setErrorDeCarga(null);
    } catch (e) {
      // Si me bajé o me sacaron de la ronda, el chat deja de verse.
      if (e instanceof ApiError && (e.status === 403 || e.status === 404)) setSala(null);
      setErrorDeCarga(mensajeDeError(e));
    }
  }, [id, mostrar]);

  useCargarAlEnfocar(cargar);
  useTiempoReal({
    alRecibir: (mensaje) => {
      if (mensaje.rondaId === id) mostrar([mensaje]);
    },
    alConectar: cargar,
  });

  async function cargarViejos() {
    if (!hayMas || cargandoViejos.current) return;
    cargandoViejos.current = true;
    try {
      const pagina = await obtenerMensajes(id, mensajes[mensajes.length - 1].id);
      mostrar(pagina);
      setHayMas(pagina.length === MENSAJES_POR_PAGINA);
    } catch {
      // Se reintenta al volver a llegar arriba.
    }
    cargandoViejos.current = false;
  }

  async function enviar() {
    const contenido = texto.trim();
    if (!contenido || enviando) return;
    setEnviando(true);
    setErrorDeEnvio(null);
    try {
      mostrar([await enviarMensaje(id, contenido)]);
      // Conserva lo que se haya escrito mientras se enviaba.
      setTexto((actual) => (actual === texto ? '' : actual));
    } catch (e) {
      if (e instanceof ApiError && e.codigo === 'CHAT_CERRADO') setCerrado(true);
      setErrorDeEnvio(mensajeDeError(e));
    }
    setEnviando(false);
  }

  if (!sala) {
    return (
      <View style={[styles.pantalla, styles.centrado]}>
        {errorDeCarga ? (
          <>
            <Text style={styles.aviso}>{errorDeCarga}</Text>
            <Boton texto="Reintentar" onPress={cargar} />
          </>
        ) : (
          <ActivityIndicator color={colores.tinta} size="large" />
        )}
      </View>
    );
  }

  const yo = usuarioActualId();
  const puedeEnviar = texto.trim().length > 0 && !enviando;
  return (
    <SafeAreaView edges={['bottom']} style={styles.pantalla}>
      <Stack.Screen options={{ title: sala.titulo }} />
      <KeyboardAvoidingView
        style={styles.flex}
        behavior={Platform.OS === 'ios' ? 'padding' : 'height'}
        keyboardVerticalOffset={Platform.OS === 'ios' ? 96 : 0}>
        {mensajes.length === 0 ? (
          <View style={styles.centrado}>
            <Text style={styles.aviso}>Todavía no hay mensajes.</Text>
          </View>
        ) : (
          // Invertida: el índice 0 es el más nuevo y queda abajo.
          <FlatList
            inverted
            data={mensajes}
            keyExtractor={(mensaje) => mensaje.id}
            contentContainerStyle={styles.lista}
            keyboardShouldPersistTaps="handled"
            onEndReached={cargarViejos}
            onEndReachedThreshold={0.5}
            renderItem={({ item, index }) => {
              const anterior = mensajes[index + 1];
              const dia = formatearDia(item.creadoEn);
              const cambiaDia = !anterior || formatearDia(anterior.creadoEn) !== dia;
              return (
                <View style={styles.item}>
                  {cambiaDia ? <Text style={styles.dia}>{dia}</Text> : null}
                  <Burbuja
                    mensaje={item}
                    esMio={item.autor.id === yo}
                    mostrarAutor={cambiaDia || anterior.autor.id !== item.autor.id}
                  />
                </View>
              );
            }}
          />
        )}
        {errorDeEnvio && !cerrado ? (
          <Text accessibilityRole="alert" style={styles.error}>
            {errorDeEnvio}
          </Text>
        ) : null}
        {cerrado ? (
          <Text style={styles.cerrado}>Este chat ya cerró. Podés leerlo, pero no escribir.</Text>
        ) : (
          <View style={styles.redactar}>
            <TextInput
              accessibilityLabel="Mensaje"
              value={texto}
              onChangeText={setTexto}
              placeholder="Escribí un mensaje"
              placeholderTextColor="#6B7068"
              maxLength={1000}
              multiline
              style={styles.input}
            />
            <Pressable
              accessibilityRole="button"
              accessibilityState={{ disabled: !puedeEnviar }}
              disabled={!puedeEnviar}
              onPress={enviar}
              style={[styles.enviar, !puedeEnviar && styles.atenuado]}>
              <Text style={styles.enviarTexto}>Enviar</Text>
            </Pressable>
          </View>
        )}
      </KeyboardAvoidingView>
    </SafeAreaView>
  );
}

const styles = StyleSheet.create({
  pantalla: {
    flex: 1,
    backgroundColor: colores.fondo,
  },
  flex: {
    flex: 1,
  },
  centrado: {
    flex: 1,
    alignItems: 'center',
    justifyContent: 'center',
    gap: 16,
    padding: 24,
  },
  aviso: {
    color: colores.tinta,
    fontSize: 15,
    textAlign: 'center',
  },
  lista: {
    padding: 12,
  },
  item: {
    marginTop: 6,
  },
  dia: {
    marginVertical: 10,
    color: colores.tinta,
    fontSize: 12,
    fontWeight: '700',
    textAlign: 'center',
  },
  error: {
    paddingHorizontal: 16,
    paddingVertical: 8,
    color: colores.rojo,
    fontSize: 14,
    fontWeight: '700',
  },
  cerrado: {
    padding: 16,
    color: colores.tinta,
    fontSize: 14,
    fontWeight: '700',
    textAlign: 'center',
    backgroundColor: colores.papel,
  },
  redactar: {
    flexDirection: 'row',
    alignItems: 'flex-end',
    gap: 8,
    padding: 10,
    borderTopWidth: 2,
    borderTopColor: colores.tinta,
    backgroundColor: colores.papel,
  },
  input: {
    flex: 1,
    minHeight: 46,
    maxHeight: 120,
    paddingHorizontal: 12,
    paddingVertical: 11,
    borderRadius: 10,
    borderWidth: 2,
    borderColor: colores.tinta,
    backgroundColor: '#FFFFFF',
    color: colores.tinta,
    fontSize: 16,
  },
  enviar: {
    height: 46,
    justifyContent: 'center',
    paddingHorizontal: 16,
    borderRadius: 10,
    borderWidth: 2,
    borderColor: colores.tinta,
    backgroundColor: colores.verde,
  },
  atenuado: {
    opacity: 0.5,
  },
  enviarTexto: {
    color: colores.papel,
    fontSize: 15,
    fontWeight: '800',
  },
});
