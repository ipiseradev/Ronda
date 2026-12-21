import { PantallaVacia } from '@/components/PantallaVacia';
import { Link } from 'expo-router';
export default function ExplorarScreen() {
  return (
    <PantallaVacia titulo="Explorar (mapa + lista)">
      <Link href={{ pathname: '/ronda/[id]', params: { id: 'demo' } }}>Ver ronda de ejemplo</Link>
    </PantallaVacia>
  );
}
