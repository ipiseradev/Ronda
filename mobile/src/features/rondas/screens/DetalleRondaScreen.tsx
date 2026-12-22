import { Link, router, useLocalSearchParams } from 'expo-router';
import { useCallback, useState } from 'react';
import {
  ActivityIndicator,
  KeyboardAvoidingView,
  Platform,
  RefreshControl,
  ScrollView,
  StyleSheet,
  Text,
  View,
} from 'react-native';

import { Avatar } from '@/components/Avatar';
import { Boton } from '@/components/Boton';
import { anotarse, bajarse, cancelarRonda, obtenerRonda, type RondaDetalle } from '@/features/rondas/api/rondasApi';
import { Aportes } from '@/features/rondas/components/Aportes';
import { Tarjeta } from '@/features/rondas/components/Tarjeta';
import { formatearFechaLarga } from '@/lib/fechaBuenosAires';
import { ApiError, mensajeDeError } from '@/lib/http';
import { useCargarAlEnfocar } from '@/lib/useCargarAlEnfocar';
import { colores } from '@/theme/colores';

const MINIMO_CONFIRMADA = 4;

export default function DetalleRondaScreen() {
  const { id } = useLocalSearchParams<{ id: string }>();
  const [ronda, setRonda] = useState<RondaDetalle | null>(null);
  const [errorDeCarga, setErrorDeCarga] = useState<string | null>(null);
  const [refrescando, setRefrescando] = useState(false);

  const cargar = useCallback(async () => {
    try {
      setRonda(await obtenerRonda(id));
      setErrorDeCarga(null);
    } catch (error) {
      if (error instanceof ApiError && error.codigo === 'NO_ENCONTRADO') {
        setRonda(null);
        setErrorDeCarga('Esta ronda ya no está disponible.');
      } else {
        setErrorDeCarga(mensajeDeError(error));
      }
    }
  }, [id]);

  useCargarAlEnfocar(cargar);

  async function refrescar() {
    setRefrescando(true);
    await cargar();
    setRefrescando(false);
  }

  if (!ronda) {
    return (
      <View style={[styles.pantalla, styles.centrado]}>
        {errorDeCarga ? (
          <>
            <Text style={styles.errorDeCarga}>{errorDeCarga}</Text>
            <Boton texto="Reintentar" onPress={cargar} />
          </>
        ) : (
          <ActivityIndicator color={colores.tinta} size="large" />
        )}
      </View>
    );
  }

  return (
    <KeyboardAvoidingView
      style={styles.pantalla}
      behavior={Platform.OS === 'ios' ? 'padding' : 'height'}
      keyboardVerticalOffset={Platform.OS === 'ios' ? 96 : 0}>
      <ScrollView
        contentContainerStyle={styles.contenido}
        keyboardShouldPersistTaps="handled"
        refreshControl={<RefreshControl refreshing={refrescando} onRefresh={refrescar} tintColor={colores.tinta} />}>
        {errorDeCarga ? <Text style={styles.error}>{errorDeCarga}</Text> : null}
        <Datos ronda={ronda} />
        <Participacion ronda={ronda} onRonda={setRonda} recargar={cargar} />
        <Tarjeta titulo={`Quiénes van (${ronda.cupoOcupado} de ${ronda.cupoMaximo})`}>
          {ronda.participantes.map((persona) => (
            <View key={persona.id} style={styles.persona}>
              <Avatar nombre={persona.nombreVisible} fotoUrl={persona.fotoUrl} />
              <Text style={[styles.texto, styles.flex]}>{persona.nombreVisible}</Text>
              {persona.rol === 'ORGANIZADOR' ? <Text style={styles.organiza}>Organiza</Text> : null}
            </View>
          ))}
        </Tarjeta>
        <Aportes
          rondaId={ronda.id}
          aportes={ronda.aportes}
          puedeEditar={ronda.soyParticipante && ronda.estado === 'ABIERTA'}
          onCambio={cargar}
        />
        <View style={styles.enlaces}>
          {ronda.soyParticipante ? (
            <Link href={{ pathname: '/ronda/[id]/chat', params: { id: ronda.id } }} style={styles.enlace}>
              Chat de la ronda
            </Link>
          ) : null}
          <Link href={{ pathname: '/reportar', params: { rondaId: ronda.id } }} style={styles.enlace}>
            Reportar / Bloquear
          </Link>
        </View>
      </ScrollView>
    </KeyboardAvoidingView>
  );
}

function Datos({ ronda }: { ronda: RondaDetalle }) {
  const { lugar } = ronda;
  return (
    <Tarjeta titulo={ronda.titulo}>
      <Text style={styles.estado}>{textoDeEstado(ronda)}</Text>
      {ronda.descripcion ? <Text style={styles.texto}>{ronda.descripcion}</Text> : null}
      <View>
        <Text style={styles.destacado}>{formatearFechaLarga(ronda.inicio)}</Text>
        <Text style={styles.texto}>Dura {ronda.duracionMin} minutos</Text>
      </View>
      <View>
        <Text style={styles.destacado}>{lugar.nombre}</Text>
        <Text style={styles.texto}>{[lugar.direccion, lugar.barrio, lugar.ciudad].filter(Boolean).join(', ')}</Text>
      </View>
    </Tarjeta>
  );
}

function textoDeEstado(ronda: RondaDetalle): string {
  if (ronda.estado === 'CANCELADA') return 'Cancelada';
  if (ronda.estado === 'FINALIZADA') return 'Ya terminó';
  if (yaEmpezo(ronda)) return 'Ya empezó';
  if (ronda.confirmada) return 'Confirmada';
  const faltan = MINIMO_CONFIRMADA - ronda.cupoOcupado;
  return faltan === 1 ? 'Falta 1 persona para confirmarla' : `Faltan ${faltan} personas para confirmarla`;
}

function yaEmpezo(ronda: RondaDetalle): boolean {
  return new Date(ronda.inicio).getTime() <= Date.now();
}

type ParticipacionProps = {
  ronda: RondaDetalle;
  onRonda: (ronda: RondaDetalle) => void;
  recargar: () => Promise<void>;
};

/** Anotarse o bajarse; para quien organiza, editar o cancelar. Si el backend lo rechaza, muestra por qué y actualiza la ronda. */
function Participacion({ ronda, onRonda, recargar }: ParticipacionProps) {
  const [ocupado, setOcupado] = useState(false);
  const [confirmando, setConfirmando] = useState(false);
  const [error, setError] = useState<string | null>(null);

  async function hacer(accion: () => Promise<void>) {
    if (ocupado) return;
    setOcupado(true);
    setError(null);
    try {
      await accion();
    } catch (e) {
      setError(mensajeDeError(e));
      await recargar();
    }
    setConfirmando(false);
    setOcupado(false);
  }

  const anotar = () => hacer(async () => onRonda(await anotarse(ronda.id)));
  const cancelar = () => hacer(async () => onRonda(await cancelarRonda(ronda.id)));
  const bajar = () =>
    hacer(async () => {
      await bajarse(ronda.id);
      await recargar();
    });

  const vigente = ronda.estado === 'ABIERTA' && !yaEmpezo(ronda);
  let contenido = null;
  if (ronda.soyOrganizador) {
    contenido = (
      <>
        <Text style={styles.aviso}>Organizás esta ronda.</Text>
        {vigente && confirmando ? (
          <>
            <Text style={styles.texto}>
              Nadie más va a poder anotarse y quienes van la verán como cancelada. No se puede deshacer.
            </Text>
            <Boton texto="Sí, cancelarla" variante="peligro" onPress={cancelar} cargando={ocupado} />
            <Boton texto="No, volver" variante="secundario" onPress={() => setConfirmando(false)} />
          </>
        ) : null}
        {vigente && !confirmando ? (
          <>
            <Boton
              texto="Editar"
              onPress={() => router.push({ pathname: '/ronda/[id]/editar', params: { id: ronda.id } })}
            />
            <Boton texto="Cancelar ronda" variante="secundario" onPress={() => setConfirmando(true)} />
          </>
        ) : null}
      </>
    );
  } else if (ronda.soyParticipante) {
    contenido = (
      <>
        <Text style={styles.aviso}>{vigente ? '¡Estás en esta ronda!' : 'Estuviste anotado en esta ronda.'}</Text>
        {vigente && confirmando ? (
          <>
            <Text style={styles.texto}>Se libera tu lugar y se borra lo que ibas a llevar.</Text>
            <Boton texto="Sí, bajarme" variante="peligro" onPress={bajar} cargando={ocupado} />
            <Boton texto="Me quedo" variante="secundario" onPress={() => setConfirmando(false)} />
          </>
        ) : null}
        {vigente && !confirmando ? (
          <Boton texto="Bajarme" variante="secundario" onPress={() => setConfirmando(true)} />
        ) : null}
      </>
    );
  } else if (vigente) {
    contenido =
      ronda.cupoOcupado < ronda.cupoMaximo ? (
        <Boton texto="Anotarme" onPress={anotar} cargando={ocupado} />
      ) : (
        <Text style={styles.aviso}>La ronda está completa.</Text>
      );
  }

  if (!contenido && !error) return null;
  return (
    <View style={styles.participacion}>
      {contenido}
      {error ? (
        <Text accessibilityRole="alert" style={styles.error}>
          {error}
        </Text>
      ) : null}
    </View>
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
    alignItems: 'center',
    justifyContent: 'center',
    gap: 16,
    padding: 24,
  },
  contenido: {
    width: '100%',
    maxWidth: 560,
    alignSelf: 'center',
    padding: 16,
    paddingBottom: 32,
    gap: 16,
  },
  texto: {
    color: colores.tinta,
    fontSize: 15,
    lineHeight: 21,
  },
  destacado: {
    color: colores.tinta,
    fontSize: 16,
    fontWeight: '700',
  },
  estado: {
    color: colores.verde,
    fontSize: 14,
    fontWeight: '700',
  },
  persona: {
    flexDirection: 'row',
    alignItems: 'center',
    gap: 12,
  },
  organiza: {
    color: colores.verde,
    fontSize: 13,
    fontWeight: '700',
  },
  participacion: {
    gap: 10,
  },
  aviso: {
    color: colores.tinta,
    fontSize: 16,
    fontWeight: '700',
    textAlign: 'center',
  },
  error: {
    color: colores.rojo,
    fontSize: 14,
    fontWeight: '700',
    textAlign: 'center',
  },
  errorDeCarga: {
    color: colores.tinta,
    fontSize: 16,
    textAlign: 'center',
  },
  enlaces: {
    alignItems: 'center',
  },
  enlace: {
    color: colores.tinta,
    fontSize: 15,
    fontWeight: '700',
    textDecorationLine: 'underline',
    padding: 12,
  },
});
