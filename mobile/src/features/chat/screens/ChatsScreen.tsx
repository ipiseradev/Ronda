import { PantallaVacia } from '@/components/PantallaVacia';
import { Link } from 'expo-router';
export default function ChatsScreen() {
  return (
    <PantallaVacia titulo="Chats">
      <Link href={{ pathname: '/ronda/[id]/chat', params: { id: 'demo' } }}>Chat de ejemplo</Link>
    </PantallaVacia>
  );
}
