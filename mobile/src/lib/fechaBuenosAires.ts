const ZONA_BUENOS_AIRES = 'America/Argentina/Buenos_Aires';

const formateadorDia = new Intl.DateTimeFormat('es-AR', { day: '2-digit', timeZone: ZONA_BUENOS_AIRES });
const formateadorMes = new Intl.DateTimeFormat('es-AR', { month: 'short', timeZone: ZONA_BUENOS_AIRES });
const formateadorHora = new Intl.DateTimeFormat('es-AR', {
  hour: '2-digit',
  minute: '2-digit',
  hour12: false,
  timeZone: ZONA_BUENOS_AIRES,
});

/** Convierte un instante UTC (ISO 8601, como llega del backend) a hora de Buenos Aires. */
export function formatearInicioBuenosAires(inicioUtc: string) {
  const fecha = new Date(inicioUtc);
  return {
    dia: formateadorDia.format(fecha),
    mes: formateadorMes.format(fecha).replace('.', '').toUpperCase(),
    hora: formateadorHora.format(fecha),
  };
}
