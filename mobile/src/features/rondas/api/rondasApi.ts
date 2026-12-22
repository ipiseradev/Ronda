import { pedir } from '@/lib/sesion';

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

export function obtenerRondasExplorables(): Promise<RondaResumen[]> {
  return pedir('/rondas');
}
