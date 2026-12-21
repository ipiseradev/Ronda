# Roadmap del MVP

Cada etapa termina con: tests verdes, documentación (`docs/`) actualizada y la app funcionando de punta a punta.

## Etapa 0: Estructura ✅
- [x] Monorepo `mobile/`, `backend/`, `docs/`
- [x] Docker Compose con PostgreSQL, `.env.example`
- [x] Backend arranca con Flyway (`V1__esquema_inicial.sql`) y health check; todo lo demás protegido por JWT
- [x] App con Expo Router: 10 pantallas vacías y barra inferior
- [x] ADRs, modelo de datos y contrato de API

## Etapa 1: Cuentas
- [ ] Backend: registro (validación +18), login, refresh con rotación, logout
- [ ] Manejo de errores uniforme (`ProblemDetail` + `codigo`)
- [ ] Mobile: Registro y Login conectados, tokens en `expo-secure-store`, redirección según sesión
- [ ] `GET/PATCH /me` y pantalla Perfil

## Etapa 2: Rondas y cupo
- [ ] Carga inicial de lugares aprobados (migración de datos)
- [ ] Armar ronda (solo lugares aprobados, cupo 4–10)
- [ ] Anotarse / bajarse sin sobreventa + **test de concurrencia**
- [ ] Aportes (qué lleva cada uno)
- [ ] Detalle de ronda y Mis rondas

## Etapa 3: Explorar
- [ ] Búsqueda por cercanía y fecha (lat/lng sin persistir, distancia redondeada)
- [ ] Mapa (`react-native-maps`) + lista
- [ ] Permiso de ubicación solo "mientras se usa"

## Etapa 4: Chat
- [ ] Historial paginado y envío por REST, solo participantes
- [ ] Cierre del chat (`chat_cierra_en`) y modo solo lectura
- [ ] Tiempo real (WebSocket/STOMP) y pantalla Chats

## Etapa 5: Seguridad y moderación
- [ ] Bloquear / desbloquear con filtro bidireccional en todos los listados
- [ ] Reportar usuario, ronda o mensaje
- [ ] Panel mínimo de moderación (reportes, aprobación de lugares, suspensión)
- [ ] Rate limiting en auth y mensajes

## Etapa 6: Diseño visual
- [ ] Tema centralizado (colores, bordes, sombras, tipografías)
- [ ] Componentes base: Button, TicketCard, Chip, Input, TabBar propio
- [ ] Aplicar a todas las pantallas

## Etapa 7: Beta cerrada
- [ ] Notificaciones push (recordatorio de ronda, nuevo mensaje)
- [ ] Términos, privacidad y guía de convivencia
- [ ] Build con EAS, despliegue del backend y base gestionada
- [ ] Prueba con un grupo chico en una ciudad
