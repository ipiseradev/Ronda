import { Redirect } from 'expo-router';

// Sin auth todavía: entra directo a Explorar. En la etapa 1 redirige a /login si no hay sesión.
export default function Index() {
  return <Redirect href="/explorar" />;
}
