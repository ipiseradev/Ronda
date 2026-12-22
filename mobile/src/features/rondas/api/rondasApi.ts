import { config } from '@/lib/config';

export type LugarResumen = {
  id: string;
  nombre: string;
  barrio: string | null;
  ciudad: string;
};

/** Espeja RondaResumenResponse del backend (RondaService.aResumen). */
export type RondaResumen = {
  id: string;
  titulo: string;
  descripcion: string | null;
  inicio: string;
  duracionMin: number;
  cupoMaximo: number;
  cupoOcupado: number;
  estado: string;
  lugar: LugarResumen;
  distanciaKm: number | null;
};

export async function obtenerRondasExplorables(): Promise<RondaResumen[]> {
  const respuesta = await fetch(`${config.apiUrl}/rondas`);
  if (!respuesta.ok) {
    throw new Error(`No se pudieron cargar las rondas (HTTP ${respuesta.status})`);
  }
  return respuesta.json();
}
