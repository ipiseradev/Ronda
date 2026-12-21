# ADR 0001: Monorepo y stack

**Estado:** aceptada · **Fecha:** 2026-12-21

## Contexto
Equipo chico, una app móvil y una API. Se desarrolla en Windows 11.

## Decisión
- Un solo repositorio con `/mobile`, `/backend` y `/docs`.
- **Mobile:** React Native + Expo (SDK 58) + TypeScript, Expo Router con rutas en `src/app/`.
- **Backend:** Java 21 + Spring Boot 4.2, Maven (wrapper incluido), Flyway, PostgreSQL 17 vía Docker Compose.
- **Organización por funcionalidad** (auth, rondas, chat, perfil, moderación) en ambos lados.
  En el backend, cada módulo tiene capas `controller / service / repository / dto / domain`.
  En mobile, `src/app/` solo contiene rutas finas que reexportan pantallas de `src/features/<módulo>/screens`.
- Configuración por variables de entorno; un único `.env` en la raíz para Docker y backend.

## Consecuencias
- Un cambio de API y su consumo pueden ir en el mismo PR.
- Los módulos solo se comunican a través de sus `service`, nunca accediendo al `repository` de otro módulo.
