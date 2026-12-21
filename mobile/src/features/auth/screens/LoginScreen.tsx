import { PantallaVacia } from '@/components/PantallaVacia';
import { Link } from 'expo-router';
export default function LoginScreen() {
  return (
    <PantallaVacia titulo="Login">
      <Link href="/registro">Crear cuenta</Link>
      <Link href="/explorar">Entrar</Link>
    </PantallaVacia>
  );
}
