import { Redirect } from 'expo-router';

import { useSesion } from '@/features/auth/SesionProvider';

export default function Index() {
  return <Redirect href={useSesion() === 'abierta' ? '/explorar' : '/login'} />;
}
