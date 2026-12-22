import { router } from 'expo-router';
import { useState } from 'react';

import { crearRonda } from '@/features/rondas/api/rondasApi';
import { FormularioRonda } from '@/features/rondas/components/FormularioRonda';

export default function ArmarRondaScreen() {
  // La pestaña queda montada: cambiar la key vacía el formulario después de crear.
  const [creadas, setCreadas] = useState(0);
  return (
    <FormularioRonda
      key={creadas}
      textoBoton="Armar ronda"
      onEnviar={async (datos) => {
        const { id } = await crearRonda(datos);
        setCreadas((n) => n + 1);
        router.push({ pathname: '/ronda/[id]', params: { id } });
      }}
    />
  );
}
