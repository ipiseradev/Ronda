import { PantallaVacia } from '@/components/PantallaVacia';
import { Link } from 'expo-router';
export default function PerfilScreen() {
  return (
    <PantallaVacia titulo="Perfil">
      <Link href="/login">Cerrar sesión</Link>
    </PantallaVacia>
  );
}
