# ADR 0005: Bloqueos y visibilidad

**Estado:** aceptada · **Fecha:** 2026-12-21

## Decisión
El bloqueo se aplica **en ambas direcciones** aunque lo inicie una sola persona. Si A bloquea a B:
- Ninguno ve en Explorar rondas donde el otro esté (como organizador o participante activo).
- Ninguno puede anotarse a una ronda donde esté el otro (`409 CONFLICTO_DE_BLOQUEO`, sin revelar el motivo exacto).
- El perfil del otro devuelve `404`.
- Si ya compartían una ronda futura, la persona bloqueada queda fuera y su lugar se libera.
  Si la organiza la persona bloqueada, sale quien bloqueó.
- En rondas pasadas nadie sale, pero dejan de verse entre participantes, aportes y mensajes.

Se implementa en `BloqueoConsultas`: `existeBloqueoEntre(a, b)` para un par e `idsConBloqueo(usuario)`,
que las consultas de listado usan para filtrar (`NOT IN` / `NOT EXISTS`).

## Consecuencias
- B no puede deducir fácilmente que fue bloqueado (simplemente deja de ver).
- Las consultas de Explorar llevan un `NOT EXISTS` extra; se cubre con índices en ambas columnas de `bloqueo`.
