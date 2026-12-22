/** Fechas y horas escritas a mano en los formularios. */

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

/** "1730" → "17:30" */
export function formatearHora(texto: string): string {
  const digitos = texto.replace(/\D/g, '').slice(0, 4);
  return [digitos.slice(0, 2), digitos.slice(2)].filter(Boolean).join(':');
}

export function esHoraValida(texto: string): boolean {
  return /^([01]\d|2[0-3]):[0-5]\d$/.test(texto);
}
