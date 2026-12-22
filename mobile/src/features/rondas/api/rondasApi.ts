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

export type Lugar = LugarResumen & { direccion: string };

export type CategoriaAporte = 'YERBA' | 'TERMO' | 'MATE' | 'COMIDA' | 'OTRO';

export type UsuarioResumen = {
  id: string;
  nombreVisible: string;
  fotoUrl: string | null;
};

export type Participante = UsuarioResumen & { rol: 'ORGANIZADOR' | 'PARTICIPANTE' };

export type Aporte = {
  id: string;
  categoria: CategoriaAporte;
  descripcion: string;
  usuario: UsuarioResumen;
};

/** Espeja RondaDetalleResponse del backend. */
export type RondaDetalle = Omit<RondaResumen, 'lugar' | 'distanciaKm'> & {
  confirmada: boolean;
  chatCierraEn: string;
  lugar: Lugar;
  participantes: Participante[];
  aportes: Aporte[];
  soyParticipante: boolean;
  soyOrganizador: boolean;
};

export function obtenerRonda(id: string): Promise<RondaDetalle> {
  return pedir(`/rondas/${id}`);
}

export function anotarse(id: string): Promise<RondaDetalle> {
  return pedir(`/rondas/${id}/participaciones`, { metodo: 'POST' });
}

export function bajarse(id: string): Promise<void> {
  return pedir(`/rondas/${id}/participaciones/me`, { metodo: 'DELETE' });
}

export function agregarAporte(rondaId: string, categoria: CategoriaAporte, descripcion: string): Promise<Aporte> {
  return pedir(`/rondas/${rondaId}/aportes`, { metodo: 'POST', cuerpo: { categoria, descripcion } });
}

export function quitarAporte(rondaId: string, aporteId: string): Promise<void> {
  return pedir(`/rondas/${rondaId}/aportes/${aporteId}`, { metodo: 'DELETE' });
}

export type TipoMisRondas = 'proximas' | 'pasadas' | 'organizadas';

export function obtenerMisRondas(tipo: TipoMisRondas): Promise<RondaResumen[]> {
  return pedir(`/me/rondas?tipo=${tipo}`);
}

/** Solo los aprobados. */
export function obtenerLugares(): Promise<Lugar[]> {
  return pedir('/lugares');
}

export type DatosRonda = {
  lugarId: string;
  titulo: string;
  /** Vacía si no tiene. */
  descripcion: string;
  /** Instante ISO 8601. */
  inicio: string;
  duracionMin: number;
  cupoMaximo: number;
};

export function crearRonda(datos: DatosRonda): Promise<RondaDetalle> {
  return pedir('/rondas', { metodo: 'POST', cuerpo: datos });
}

export function editarRonda(id: string, datos: DatosRonda): Promise<RondaDetalle> {
  return pedir(`/rondas/${id}`, { metodo: 'PATCH', cuerpo: datos });
}

export function cancelarRonda(id: string): Promise<RondaDetalle> {
  return pedir(`/rondas/${id}/cancelar`, { metodo: 'POST' });
}
