import { Link } from 'expo-router';
import { useRef, useState } from 'react';

import { Boton } from '@/components/Boton';
import { Campo, type CampoRef } from '@/components/Campo';
import { iniciarSesion } from '@/features/auth/api/authApi';
import { estiloEnlace, FormularioAuth } from '@/features/auth/components/FormularioAuth';
import { errorDeEmail } from '@/features/auth/validaciones';
import { mensajeDeError } from '@/lib/http';

export default function LoginScreen() {
  const [email, setEmail] = useState('');
  const [password, setPassword] = useState('');
  const [errores, setErrores] = useState<{ email?: string; password?: string }>({});
  const [errorGeneral, setErrorGeneral] = useState<string | null>(null);
  const [enviando, setEnviando] = useState(false);
  const passwordRef = useRef<CampoRef>(null);

  async function entrar() {
    if (enviando) return;
    const nuevos = { email: errorDeEmail(email), password: password ? undefined : 'Escribí tu contraseña.' };
    setErrores(nuevos);
    setErrorGeneral(null);
    if (nuevos.email || nuevos.password) return;

    setEnviando(true);
    try {
      // Al abrirse la sesión, el layout raíz cambia de pantalla solo.
      await iniciarSesion(email.trim(), password);
    } catch (error) {
      setErrorGeneral(mensajeDeError(error));
      setEnviando(false);
    }
  }

  return (
    <FormularioAuth
      titulo="Iniciar sesión"
      error={errorGeneral}
      pie={
        <Link href="/registro" replace style={estiloEnlace}>
          Crear una cuenta
        </Link>
      }>
      <Campo
        etiqueta="Email"
        value={email}
        onChangeText={setEmail}
        error={errores.email}
        autoCapitalize="none"
        autoComplete="email"
        autoCorrect={false}
        inputMode="email"
        maxLength={254}
        returnKeyType="next"
        submitBehavior="submit"
        onSubmitEditing={() => passwordRef.current?.focus()}
      />
      <Campo
        ref={passwordRef}
        etiqueta="Contraseña"
        value={password}
        onChangeText={setPassword}
        error={errores.password}
        autoCapitalize="none"
        autoComplete="current-password"
        maxLength={72}
        secureTextEntry
        returnKeyType="go"
        onSubmitEditing={entrar}
      />
      <Boton texto="Entrar" onPress={entrar} cargando={enviando} />
    </FormularioAuth>
  );
}
