import { borrarSeguro, guardarSeguro, leerSeguro } from '@/lib/almacenSeguro';
import { ApiError, pedirSinSesion, type Opciones } from '@/lib/http';

/** Espeja TokensResponse del backend. */
export type Tokens = {
  accessToken: string;
  refreshToken: string;
};

const CLAVE = 'ronda.sesion';
const MARGEN_MS = 30_000;

let tokens: Tokens | null = null;
let renovacion: Promise<Tokens> | null = null;
const oyentes = new Set<() => void>();

export const haySesion = () => tokens !== null;

/** Id de quien inició sesión, leído del access token. */
export function usuarioActualId(): string | null {
  return leerAccessToken()?.sub ?? null;
}

function leerAccessToken(): { sub: string; exp: number } | null {
  try {
    const datos = tokens!.accessToken.split('.')[1].replace(/-/g, '+').replace(/_/g, '/');
    return JSON.parse(atob(datos));
  } catch {
    return null;
  }
}

/**
 * Token para conexiones que no pasan por `pedir` (el chat en vivo). Lo renueva si está por
 * vencer o si `forzar`, para cuando el servidor lo rechazó.
 */
export async function accessTokenVigente(forzar = false): Promise<string> {
  if (!tokens) throw new ApiError('NO_AUTENTICADO', 'No hay una sesión abierta.', 401);
  const vence = (leerAccessToken()?.exp ?? 0) * 1000;
  const vigentes = forzar || vence - Date.now() < MARGEN_MS ? await renovar() : tokens;
  return vigentes.accessToken;
}

/** Avisa cuando se abre o se cierra la sesión. Devuelve cómo dejar de escuchar. */
export function alCambiarSesion(oyente: () => void) {
  oyentes.add(oyente);
  return () => {
    oyentes.delete(oyente);
  };
}

/** Recupera la sesión guardada al abrir la app. */
export async function restaurarSesion(): Promise<void> {
  try {
    const guardado = await leerSeguro(CLAVE);
    tokens = guardado ? JSON.parse(guardado) : null;
  } catch {
    tokens = null; // Ilegible (por ejemplo, tras restaurar un backup): hay que volver a entrar.
  }
  avisar();
}

export async function abrirSesion(nuevos: Tokens): Promise<void> {
  await guardar(nuevos);
  avisar();
}

/** Cierra en el teléfono aunque no haya conexión; revocar en el servidor es best effort. */
export async function cerrarSesion(): Promise<void> {
  const anteriores = tokens;
  if (anteriores) revocar(anteriores);
  await olvidar();
}

/** Pedido con sesión: si el access token venció, lo renueva y reintenta una vez. */
export async function pedir<T>(ruta: string, opciones: Opciones = {}): Promise<T> {
  const usado = tokens?.accessToken;
  try {
    return await pedirSinSesion<T>(ruta, { ...opciones, token: usado });
  } catch (error) {
    if (!(error instanceof ApiError) || error.status !== 401 || !tokens) throw error;
    // Si otro pedido ya renovó mientras este esperaba, alcanza con reintentar.
    const vigentes = tokens.accessToken === usado ? await renovar() : tokens;
    return pedirSinSesion<T>(ruta, { ...opciones, token: vigentes.accessToken });
  }
}

/**
 * Una sola renovación a la vez: el backend toma el segundo uso de un refresh token
 * como un robo y cierra todas las sesiones de la cuenta (ADR 0002).
 */
function renovar(): Promise<Tokens> {
  renovacion ??= hacerRenovacion().finally(() => {
    renovacion = null;
  });
  return renovacion;
}

async function hacerRenovacion(): Promise<Tokens> {
  const anteriores = tokens!;
  let nuevos: Tokens;
  try {
    nuevos = await pedirSinSesion<Tokens>('/auth/refresh', {
      metodo: 'POST',
      cuerpo: { refreshToken: anteriores.refreshToken },
    });
  } catch (error) {
    // Sin conexión se conserva la sesión; solo se cierra si el servidor la rechazó.
    if (error instanceof ApiError && error.status === 401 && tokens === anteriores) await olvidar();
    throw error;
  }
  if (tokens !== anteriores) {
    // Se cerró la sesión mientras se renovaba: no hay que revivirla.
    revocar(nuevos);
    throw new ApiError('NO_AUTENTICADO', 'La sesión se cerró.', 401);
  }
  await guardar(nuevos);
  return nuevos;
}

async function guardar(nuevos: Tokens) {
  tokens = nuevos;
  const { accessToken, refreshToken } = nuevos;
  try {
    await guardarSeguro(CLAVE, JSON.stringify({ accessToken, refreshToken }));
  } catch {
    // La sesión sigue en memoria; al reabrir la app habrá que volver a entrar.
  }
}

async function olvidar() {
  tokens = null;
  avisar();
  await borrarSeguro(CLAVE);
}

function revocar({ refreshToken }: Tokens) {
  pedirSinSesion('/auth/logout', { metodo: 'POST', cuerpo: { refreshToken } }).catch(() => {});
}

function avisar() {
  oyentes.forEach((oyente) => oyente());
}
