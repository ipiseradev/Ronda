import { PantallaVacia } from '@/components/PantallaVacia';
import { Link } from 'expo-router';
export default function RegistroScreen() {
  return (
    <PantallaVacia titulo="Registro">
      <Link href="/login">Ya tengo cuenta</Link>
    </PantallaVacia>
  );
}
