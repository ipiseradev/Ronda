import { config } from '@/lib/config';

const TIEMPO_MAXIMO_MS = 15_000;

/** Error de la API con el `codigo` de docs/api.md, o `SIN_CONEXION` si no hubo respuesta. */
export class ApiError extends Error {
  constructor(
    readonly codigo: string,
    mensaje: string,
    readonly status = 0,
    /** Solo en `VALIDACION`: campo → mensaje. */
    readonly errores: Record<string, string> = {},
  ) {
    super(mensaje);
    this.name = 'ApiError';
  }
}

export function mensajeDeError(error: unknown): string {
  return error instanceof ApiError ? error.message : 'Algo salió mal. Intentá de nuevo.';
}

export type Opciones = {
  metodo?: 'GET' | 'POST' | 'PATCH' | 'DELETE';
  cuerpo?: unknown;
  token?: string;
};

/** Pedido a la API sin manejo de sesión. Para endpoints con sesión, usar `pedir` de lib/sesion. */
export async function pedirSinSesion<T>(ruta: string, { metodo = 'GET', cuerpo, token }: Opciones = {}): Promise<T> {
  const headers: Record<string, string> = { Accept: 'application/json', 'Accept-Language': 'es' };
  if (cuerpo !== undefined) headers['Content-Type'] = 'application/json';
  if (token) headers.Authorization = `Bearer ${token}`;

  const corte = new AbortController();
  const reloj = setTimeout(() => corte.abort(), TIEMPO_MAXIMO_MS);
  let respuesta: Response;
  let texto: string;
  try {
    respuesta = await fetch(`${config.apiUrl}${ruta}`, {
      method: metodo,
      headers,
      body: cuerpo === undefined ? undefined : JSON.stringify(cuerpo),
      signal: corte.signal,
    });
    texto = await respuesta.text();
  } catch {
    throw new ApiError('SIN_CONEXION', 'No pudimos conectarnos. Revisá tu conexión e intentá de nuevo.');
  } finally {
    clearTimeout(reloj);
  }

  const datos = leerJson(texto);
  if (!respuesta.ok) {
    throw new ApiError(
      datos?.codigo ?? 'ERROR_INTERNO',
      datos?.detail ?? 'Algo salió mal. Intentá de nuevo.',
      respuesta.status,
      datos?.errores,
    );
  }
  return datos as T;
}

function leerJson(texto: string) {
  try {
    return texto ? JSON.parse(texto) : undefined;
  } catch {
    return undefined; // Por ejemplo, el HTML de error de un proxy.
  }
}
