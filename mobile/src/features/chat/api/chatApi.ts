import { pedir } from '@/lib/sesion';

export const MENSAJES_POR_PAGINA = 50;

/** Espeja MensajeResponse del backend. También es lo que llega en vivo. */
export type Mensaje = {
  id: string;
  rondaId: string;
  autor: { id: string; nombreVisible: string; fotoUrl: string | null };
  contenido: string;
  creadoEn: string;
};

export type ChatResumen = {
  rondaId: string;
  titulo: string;
  inicio: string;
  estadoRonda: string;
  chatCierraEn: string;
  abierto: boolean;
  ultimoMensaje: Mensaje | null;
};

export function obtenerChats(): Promise<ChatResumen[]> {
  return pedir('/me/chats');
}

/** Del más nuevo al más viejo. `antesDe`: id del más viejo ya recibido. */
export function obtenerMensajes(rondaId: string, antesDe?: string): Promise<Mensaje[]> {
  const cursor = antesDe ? `&antesDe=${antesDe}` : '';
  return pedir(`/rondas/${rondaId}/mensajes?limite=${MENSAJES_POR_PAGINA}${cursor}`);
}

export function enviarMensaje(rondaId: string, contenido: string): Promise<Mensaje> {
  return pedir(`/rondas/${rondaId}/mensajes`, { metodo: 'POST', cuerpo: { contenido } });
}
