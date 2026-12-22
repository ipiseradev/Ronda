import * as SecureStore from 'expo-secure-store';
import { Platform } from 'react-native';

/**
 * Guarda datos sensibles: Keychain en iOS, Keystore en Android.
 * SecureStore no existe en web; ahí se usa localStorage, solo para desarrollar.
 */
export async function leerSeguro(clave: string): Promise<string | null> {
  return Platform.OS === 'web' ? localStorage.getItem(clave) : SecureStore.getItemAsync(clave);
}

export async function guardarSeguro(clave: string, valor: string): Promise<void> {
  if (Platform.OS === 'web') {
    localStorage.setItem(clave, valor);
  } else {
    await SecureStore.setItemAsync(clave, valor);
  }
}

export async function borrarSeguro(clave: string): Promise<void> {
  if (Platform.OS === 'web') {
    localStorage.removeItem(clave);
  } else {
    await SecureStore.deleteItemAsync(clave);
  }
}
