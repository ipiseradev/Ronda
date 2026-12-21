import { PantallaVacia } from '@/components/PantallaVacia';
import { Link } from 'expo-router';
export default function DetalleRondaScreen() {
  return (
    <PantallaVacia titulo="Detalle de ronda">
      <Link href={{ pathname: '/ronda/[id]/chat', params: { id: 'demo' } }}>Chat de la ronda</Link>
      <Link href={{ pathname: '/reportar', params: { rondaId: 'demo' } }}>Reportar / Bloquear</Link>
    </PantallaVacia>
  );
}
