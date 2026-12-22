# Roadmap del MVP

Cada etapa termina con: tests verdes, documentación (`docs/`) actualizada y la app funcionando de punta a punta.

## Etapa 0: Estructura ✅
- [x] Monorepo `mobile/`, `backend/`, `docs/`
- [x] Docker Compose con PostgreSQL, `.env.example`
- [x] Backend arranca con Flyway (`V1__esquema_inicial.sql`) y health check; todo lo demás protegido por JWT
- [x] App con Expo Router: 10 pantallas vacías y barra inferior
- [x] ADRs, modelo de datos y contrato de API

## Etapa 1: Cuentas
- [x] Backend: registro (validación +18), login, refresh con rotación, logout
- [x] Manejo de errores uniforme (`ProblemDetail` + `codigo`)
- [x] Mobile: Registro y Login conectados, tokens en `expo-secure-store`, redirección según sesión
- [x] Backend: `GET/PATCH /me`
- [ ] Mobile: pantalla Perfil

## Etapa 2: Rondas y cupo
- [x] Carga inicial de lugares aprobados (migración de datos)
- [x] Backend: armar ronda (solo lugares aprobados, cupo 4–10)
- [x] Mobile: pantallas Armar y Editar ronda, y cancelarla
- [x] Anotarse / bajarse sin sobreventa + **test de concurrencia**
- [x] Backend: aportes (qué lleva cada uno)
- [x] Mobile: aportes
- [x] Backend: detalle de ronda y mis rondas
- [x] Mobile: pantalla Detalle
- [x] Mobile: pantalla Mis rondas

## Etapa 3: Explorar
- [x] Backend: búsqueda por cercanía y fecha (lat/lng sin persistir, distancia redondeada)
- [ ] Mobile: filtros de búsqueda
- [ ] Mapa (`react-native-maps`) + lista
- [ ] Permiso de ubicación solo "mientras se usa"

## Etapa 4: Chat
- [x] Backend: historial paginado y envío por REST, solo participantes
- [ ] Mobile: pantalla Chat
- [x] Backend: cierre del chat (`chat_cierra_en`)
- [ ] Mobile: modo solo lectura
- [x] Backend: tiempo real (WebSocket/STOMP)
- [ ] Mobile: tiempo real y pantalla Chats

## Etapa 5: Seguridad y moderación
- [x] Bloquear / desbloquear con filtro bidireccional en todos los listados
- [x] Backend: reportar usuario, ronda o mensaje
- [ ] Mobile: pantalla Reportar
- [x] Backend: API de moderación (reportes, aprobación de lugares, suspensión)
- [ ] Mobile o web: panel mínimo de moderación
- [x] Rate limiting en auth y mensajes

## Etapa 6: Diseño visual
- [ ] Tema centralizado (colores, bordes, sombras, tipografías)
- [ ] Componentes base: Button, TicketCard, Chip, Input, TabBar propio
- [ ] Aplicar a todas las pantallas

## Etapa 7: Beta cerrada
- [ ] Notificaciones push (recordatorio de ronda, nuevo mensaje)
- [ ] Términos, privacidad y guía de convivencia
- [ ] Build con EAS, despliegue del backend y base gestionada
- [ ] Prueba con un grupo chico en una ciudad
