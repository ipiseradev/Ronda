import { Boton } from '@/components/Boton';
import { PantallaVacia } from '@/components/PantallaVacia';
import { cerrarSesion } from '@/lib/sesion';

export default function PerfilScreen() {
  return (
    <PantallaVacia titulo="Perfil">
      <Boton texto="Cerrar sesión" onPress={cerrarSesion} />
    </PantallaVacia>
  );
}
