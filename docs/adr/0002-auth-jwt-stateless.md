# ADR 0002: Autenticación con JWT stateless

**Estado:** aceptada · **Fecha:** 2026-12-21

## Decisión
- Access token JWT firmado con HS256 (vida corta, ~15 min), validado con el resource server de Spring Security
  (`spring-boot-starter-security-oauth2-resource-server`, Nimbus). Sin librerías JWT extra.
- Refresh token opaco (30 días), guardado **solo como hash** en `refresh_token`, rotado en cada uso y revocable.
  Si se reusa uno ya rotado, se revocan todos los de la cuenta: puede ser robado.
- El secreto viene de `JWT_SECRET` (mínimo 32 caracteres). Nunca se versiona.
- Contraseñas con BCrypt.
- En mobile, los tokens se guardan en `expo-secure-store` (etapa 1).

## Consecuencias
- No hay sesión en el servidor; escalar horizontalmente es trivial.
- Suspender un usuario requiere revocar sus refresh tokens; el access token vence solo en minutos.
