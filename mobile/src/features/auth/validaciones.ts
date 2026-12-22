const EDAD_MINIMA = 18;

export function errorDeEmail(email: string): string | undefined {
  if (!email.trim()) return 'Escribí tu email.';
  if (!/^\S+@\S+\.\S+$/.test(email.trim())) return 'Ese email no parece válido.';
}

/** Va agregando las barras mientras se escribe: "10051990" → "10/05/1990". */
export function formatearFecha(texto: string): string {
  const digitos = texto.replace(/\D/g, '').slice(0, 8);
  return [digitos.slice(0, 2), digitos.slice(2, 4), digitos.slice(4)].filter(Boolean).join('/');
}

/** "10/05/1990" → "1990-05-10", o null si está incompleta o no existe (31/02). */
export function fechaAIso(texto: string): string | null {
  const partes = /^(\d{2})\/(\d{2})\/(\d{4})$/.exec(texto);
  if (!partes) return null;
  const [, dia, mes, anio] = partes;
  const fecha = new Date(Date.UTC(Number(anio), Number(mes) - 1, Number(dia)));
  const existe = fecha.getUTCDate() === Number(dia) && fecha.getUTCMonth() === Number(mes) - 1;
  return existe && Number(anio) >= 1900 ? `${anio}-${mes}-${dia}` : null;
}

/** Aviso temprano: la regla la garantiza el backend. */
export function errorDeNacimiento(texto: string, hoy = new Date()): string | undefined {
  const iso = fechaAIso(texto);
  if (!iso) return 'Escribí una fecha válida: DD/MM/AAAA.';
  const [anio, mes, dia] = iso.split('-').map(Number);
  if (new Date(anio + EDAD_MINIMA, mes - 1, dia) > hoy) return 'Tenés que ser mayor de 18 años.';
}
