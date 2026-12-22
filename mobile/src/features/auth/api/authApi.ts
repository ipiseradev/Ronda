import { pedirSinSesion } from '@/lib/http';
import { abrirSesion, type Tokens } from '@/lib/sesion';

export type DatosRegistro = {
  email: string;
  password: string;
  nombreVisible: string;
  /** AAAA-MM-DD */
  fechaNacimiento: string;
};

export async function iniciarSesion(email: string, password: string): Promise<void> {
  await abrirSesion(await pedirSinSesion<Tokens>('/auth/login', { metodo: 'POST', cuerpo: { email, password } }));
}

/** El backend devuelve tokens al registrar: la persona queda adentro sin pasar por el login. */
export async function registrarse(datos: DatosRegistro): Promise<void> {
  await abrirSesion(await pedirSinSesion<Tokens>('/auth/registro', { metodo: 'POST', cuerpo: datos }));
}
