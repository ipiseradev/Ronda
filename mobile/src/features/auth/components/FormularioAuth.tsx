import type { PropsWithChildren, ReactNode } from 'react';
import { KeyboardAvoidingView, Platform, ScrollView, StyleSheet, Text, View } from 'react-native';
import { SafeAreaView } from 'react-native-safe-area-context';

import { colores } from '@/theme/colores';

type Props = PropsWithChildren<{
  titulo: string;
  error?: string | null;
  pie: ReactNode;
}>;

/** Marco común de Login y Registro: fondo, tarjeta, error general y manejo del teclado. */
export function FormularioAuth({ titulo, error, pie, children }: Props) {
  return (
    <SafeAreaView style={styles.pantalla}>
      <KeyboardAvoidingView style={styles.flex} behavior={Platform.OS === 'ios' ? 'padding' : 'height'}>
        <ScrollView contentContainerStyle={styles.contenido} keyboardShouldPersistTaps="handled">
          <Text style={styles.marca}>RONDA</Text>
          <View style={styles.tarjeta}>
            <Text accessibilityRole="header" style={styles.titulo}>
              {titulo}
            </Text>
            {children}
            {error ? (
              <Text accessibilityRole="alert" style={styles.error}>
                {error}
              </Text>
            ) : null}
          </View>
          <View style={styles.pie}>{pie}</View>
        </ScrollView>
      </KeyboardAvoidingView>
    </SafeAreaView>
  );
}

const styles = StyleSheet.create({
  pantalla: {
    flex: 1,
    backgroundColor: colores.fondo,
  },
  flex: {
    flex: 1,
  },
  contenido: {
    flexGrow: 1,
    justifyContent: 'center',
    width: '100%',
    maxWidth: 460,
    alignSelf: 'center',
    padding: 20,
    gap: 20,
  },
  marca: {
    color: colores.tinta,
    fontSize: 40,
    fontWeight: '900',
    textAlign: 'center',
  },
  tarjeta: {
    gap: 16,
    padding: 20,
    borderRadius: 14,
    borderWidth: 2,
    borderColor: colores.tinta,
    backgroundColor: colores.papel,
  },
  titulo: {
    color: colores.tinta,
    fontSize: 22,
    fontWeight: '800',
  },
  error: {
    color: colores.rojo,
    fontSize: 14,
    fontWeight: '600',
  },
  pie: {
    alignItems: 'center',
  },
});

export const estiloEnlace = StyleSheet.create({
  enlace: {
    color: colores.tinta,
    fontSize: 15,
    fontWeight: '700',
    textDecorationLine: 'underline',
    padding: 12,
  },
}).enlace;
