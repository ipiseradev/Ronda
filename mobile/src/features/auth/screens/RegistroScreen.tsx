import { Link } from 'expo-router';
import { useState } from 'react';

import { Boton } from '@/components/Boton';
import { Campo } from '@/components/Campo';
import { registrarse } from '@/features/auth/api/authApi';
import { estiloEnlace, FormularioAuth } from '@/features/auth/components/FormularioAuth';
import { errorDeEmail, errorDeNacimiento } from '@/features/auth/validaciones';
import { fechaAIso, formatearFecha } from '@/lib/fechaTexto';
import { ApiError, mensajeDeError } from '@/lib/http';

type Errores = {
  nombreVisible?: string;
  email?: string;
  password?: string;
  fechaNacimiento?: string;
};

export default function RegistroScreen() {
  const [nombre, setNombre] = useState('');
  const [email, setEmail] = useState('');
  const [password, setPassword] = useState('');
  const [nacimiento, setNacimiento] = useState('');
  const [errores, setErrores] = useState<Errores>({});
  const [errorGeneral, setErrorGeneral] = useState<string | null>(null);
  const [enviando, setEnviando] = useState(false);

  async function crearCuenta() {
    if (enviando) return;
    const nuevos: Errores = {
      nombreVisible: nombre.trim() ? undefined : 'Escribí cómo querés que te vean.',
      email: errorDeEmail(email),
      password: password.length >= 8 ? undefined : 'Usá al menos 8 caracteres.',
      fechaNacimiento: errorDeNacimiento(nacimiento),
    };
    setErrores(nuevos);
    setErrorGeneral(null);
    const fechaNacimiento = fechaAIso(nacimiento);
    if (Object.values(nuevos).some(Boolean) || !fechaNacimiento) return;

    setEnviando(true);
    try {
      await registrarse({ nombreVisible: nombre.trim(), email: email.trim(), password, fechaNacimiento });
    } catch (error) {
      mostrarError(error);
      setEnviando(false);
    }
  }

  /** Lleva cada error del backend al campo que corresponde. */
  function mostrarError(error: unknown) {
    const codigo = error instanceof ApiError ? error.codigo : null;
    if (codigo === 'EMAIL_EN_USO') {
      setErrores({ email: mensajeDeError(error) });
    } else if (codigo === 'MENOR_DE_EDAD') {
      setErrores({ fechaNacimiento: mensajeDeError(error) });
    } else {
      setErrores(error instanceof ApiError ? error.errores : {});
      setErrorGeneral(mensajeDeError(error));
    }
  }

  return (
    <FormularioAuth
      titulo="Crear cuenta"
      error={errorGeneral}
      pie={
        <Link href="/login" replace style={estiloEnlace}>
          Ya tengo cuenta
        </Link>
      }>
      <Campo
        etiqueta="Nombre visible"
        value={nombre}
        onChangeText={setNombre}
        error={errores.nombreVisible}
        autoComplete="name"
        maxLength={60}
      />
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
      />
      <Campo
        etiqueta="Contraseña"
        value={password}
        onChangeText={setPassword}
        error={errores.password}
        placeholder="Al menos 8 caracteres"
        autoCapitalize="none"
        autoComplete="new-password"
        maxLength={72}
        secureTextEntry
      />
      <Campo
        etiqueta="Fecha de nacimiento"
        value={nacimiento}
        onChangeText={(texto) => setNacimiento(formatearFecha(texto))}
        error={errores.fechaNacimiento}
        placeholder="DD/MM/AAAA"
        inputMode="numeric"
        maxLength={10}
        returnKeyType="go"
        onSubmitEditing={crearCuenta}
      />
      <Boton texto="Crear cuenta" onPress={crearCuenta} cargando={enviando} />
    </FormularioAuth>
  );
}
