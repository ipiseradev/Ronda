import type { Mensaje } from '@/features/chat/api/chatApi';

/**
 * Clave que ordena igual que el backend: fecha con microsegundos y, si empatan, id.
 * Date no alcanza porque corta en milisegundos.
 */
function clave({ creadoEn, id }: Mensaje): string {
  const fraccion = /\.(\d+)/.exec(creadoEn)?.[1] ?? '';
  return `${creadoEn.slice(0, 19)}.${fraccion.padEnd(6, '0')}|${id}`;
}

/** Junta sin repetir, del más nuevo al más viejo. */
export function unirMensajes(actuales: Mensaje[], nuevos: Mensaje[]): Mensaje[] {
  const porId = new Map([...actuales, ...nuevos].map((mensaje) => [mensaje.id, mensaje]));
  return [...porId.values()].sort((a, b) => (clave(a) < clave(b) ? 1 : -1));
}
