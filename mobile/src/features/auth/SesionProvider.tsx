import { createContext, use, useEffect, useState, type PropsWithChildren } from 'react';

import { alCambiarSesion, haySesion, restaurarSesion } from '@/lib/sesion';

type Estado = 'cargando' | 'abierta' | 'cerrada';

const SesionContext = createContext<Estado | null>(null);

export function useSesion(): Estado {
  const estado = use(SesionContext);
  if (!estado) throw new Error('useSesion se usa dentro de <SesionProvider>');
  return estado;
}

export function SesionProvider({ children }: PropsWithChildren) {
  const [estado, setEstado] = useState<Estado>('cargando');

  useEffect(() => {
    const dejarDeEscuchar = alCambiarSesion(() => setEstado(haySesion() ? 'abierta' : 'cerrada'));
    restaurarSesion();
    return dejarDeEscuchar;
  }, []);

  return <SesionContext value={estado}>{children}</SesionContext>;
}
