/** Configuración leída de variables EXPO_PUBLIC_* (ver mobile/.env.example). */
export const config = {
  apiUrl: process.env.EXPO_PUBLIC_API_URL ?? 'http://localhost:8080/api/v1',
};
