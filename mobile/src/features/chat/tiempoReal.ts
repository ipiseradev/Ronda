import { Client, ReconnectionTimeMode } from '@stomp/stompjs';
import { useEffect, useRef } from 'react';

import type { Mensaje } from '@/features/chat/api/chatApi';
import { config } from '@/lib/config';
import { accessTokenVigente } from '@/lib/sesion';

type Oyente = {
  alRecibir: (mensaje: Mensaje) => void;
  /** Cada vez que se conecta. Lo que llegó sin conexión no se reenvía: hay que pedirlo. */
  alConectar: () => void;
};

const oyentes = new Set<Oyente>();
let conectado = false;
let tokenRechazado = false;

/** Una sola conexión para toda la app, abierta mientras alguna pantalla escuche. */
const cliente = new Client({
  brokerURL: config.apiUrl.replace(/^http/, 'ws').replace(/\/api\/v1\/?$/, '/ws'),
  reconnectDelay: 1_000,
  reconnectTimeMode: ReconnectionTimeMode.EXPONENTIAL,
  maxReconnectDelay: 30_000,
  connectionTimeout: 10_000,
  heartbeatIncoming: 10_000,
  heartbeatOutgoing: 10_000,
  discardWebsocketOnCommFailure: true,
  // React Native corta los mensajes de texto en el carácter NULL que usa STOMP.
  forceBinaryWSFrames: true,
  appendMissingNULLonIncoming: true,

  // El token se pide en cada intento: al reconectar, el anterior pudo haber vencido.
  beforeConnect: async () => {
    try {
      cliente.connectHeaders = { Authorization: `Bearer ${await accessTokenVigente(tokenRechazado)}` };
      tokenRechazado = false;
    } catch {
      // Sin conexión o sin sesión: el intento falla y se reintenta, salvo que ya nadie escuche.
    }
  },
  onConnect: () => {
    conectado = true;
    cliente.subscribe('/user/queue/mensajes', ({ body }) => {
      const mensaje: Mensaje = JSON.parse(body);
      oyentes.forEach((oyente) => oyente.alRecibir(mensaje));
    });
    oyentes.forEach((oyente) => oyente.alConectar());
  },
  onStompError: () => {
    tokenRechazado = true;
  },
  onWebSocketClose: () => {
    conectado = false;
  },
});

function escuchar(oyente: Oyente) {
  oyentes.add(oyente);
  if (conectado) oyente.alConectar();
  else cliente.activate();
  return () => {
    oyentes.delete(oyente);
    if (oyentes.size === 0) {
      conectado = false;
      cliente.deactivate();
    }
  };
}

/** Recibe los mensajes de todas mis rondas mientras la pantalla está montada. */
export function useTiempoReal(oyente: Oyente) {
  // Siempre el último, sin reconectar cuando cambian las funciones.
  const actual = useRef(oyente);
  useEffect(() => {
    actual.current = oyente;
  });

  useEffect(
    () =>
      escuchar({
        alRecibir: (mensaje) => actual.current.alRecibir(mensaje),
        alConectar: () => actual.current.alConectar(),
      }),
    [],
  );
}
