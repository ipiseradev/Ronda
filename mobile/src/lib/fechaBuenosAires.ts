const ZONA_BUENOS_AIRES = 'America/Argentina/Buenos_Aires';

const formateadorDia = new Intl.DateTimeFormat('es-AR', { day: '2-digit', timeZone: ZONA_BUENOS_AIRES });
const formateadorMes = new Intl.DateTimeFormat('es-AR', { month: 'short', timeZone: ZONA_BUENOS_AIRES });
const formateadorHora = new Intl.DateTimeFormat('es-AR', {
  hour: '2-digit',
  minute: '2-digit',
  hourCycle: 'h23',
  timeZone: ZONA_BUENOS_AIRES,
});

const formateadorFechaLarga = new Intl.DateTimeFormat('es-AR', {
  weekday: 'long',
  day: 'numeric',
  month: 'long',
  timeZone: ZONA_BUENOS_AIRES,
});

/** "Miércoles, 23 de diciembre, 17:00 h" */
export function formatearFechaLarga(inicioUtc: string): string {
  const fecha = new Date(inicioUtc);
  const dia = formateadorFechaLarga.format(fecha);
  return `${dia[0].toUpperCase()}${dia.slice(1)}, ${formateadorHora.format(fecha)} h`;
}

export function formatearHoraBuenosAires(instante: string): string {
  return formateadorHora.format(new Date(instante));
}

/** "Hoy", "Ayer" o "Miércoles, 23 de diciembre" */
export function formatearDia(instante: string): string {
  const dia = formateadorFechaLarga.format(new Date(instante));
  if (dia === formateadorFechaLarga.format(new Date())) return 'Hoy';
  if (dia === formateadorFechaLarga.format(new Date(Date.now() - 86_400_000))) return 'Ayer';
  return dia[0].toUpperCase() + dia.slice(1);
}

/** Corto, para listas: "17:05" si fue hoy, "23 DIC" si no. */
export function formatearMomento(instante: string): string {
  if (formatearDia(instante) === 'Hoy') return formatearHoraBuenosAires(instante);
  const { dia, mes } = formatearInicioBuenosAires(instante);
  return `${dia} ${mes}`;
}

/** Convierte un instante UTC (ISO 8601, como llega del backend) a hora de Buenos Aires. */
export function formatearInicioBuenosAires(inicioUtc: string) {
  const fecha = new Date(inicioUtc);
  return {
    dia: formateadorDia.format(fecha),
    mes: formateadorMes.format(fecha).replace('.', '').toUpperCase(),
    hora: formateadorHora.format(fecha),
  };
}

// Argentina no cambia la hora: siempre es UTC-3.
const DESFASE_MS = 3 * 60 * 60 * 1000;

/** Fecha y hora de Buenos Aires ("2026-12-23", "17:00") al instante que espera el backend. */
export function aInstante(fechaIso: string, hora: string): Date {
  return new Date(`${fechaIso}T${hora}:00-03:00`);
}

/** Inverso de aInstante, en el formato de los formularios: "23/12/2026" y "17:00". */
export function aTextoLocal(inicioUtc: string): { fecha: string; hora: string } {
  const local = new Date(new Date(inicioUtc).getTime() - DESFASE_MS).toISOString();
  const [anio, mes, dia] = local.slice(0, 10).split('-');
  return { fecha: `${dia}/${mes}/${anio}`, hora: local.slice(11, 16) };
}
