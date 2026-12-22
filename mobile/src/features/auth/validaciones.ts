import { fechaAIso } from '@/lib/fechaTexto';

const EDAD_MINIMA = 18;

export function errorDeEmail(email: string): string | undefined {
  if (!email.trim()) return 'Escribí tu email.';
  if (!/^\S+@\S+\.\S+$/.test(email.trim())) return 'Ese email no parece válido.';
}

/** Aviso temprano: la regla la garantiza el backend. */
export function errorDeNacimiento(texto: string, hoy = new Date()): string | undefined {
  const iso = fechaAIso(texto);
  if (!iso) return 'Escribí una fecha válida: DD/MM/AAAA.';
  const [anio, mes, dia] = iso.split('-').map(Number);
  if (new Date(anio + EDAD_MINIMA, mes - 1, dia) > hoy) return 'Tenés que ser mayor de 18 años.';
}
