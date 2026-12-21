# ADR 0005: Bloqueos y visibilidad

**Estado:** aceptada · **Fecha:** 2026-12-21

## Decisión
El bloqueo se aplica **en ambas direcciones** aunque lo inicie una sola persona. Si A bloquea a B:
- Ninguno ve en Explorar rondas donde el otro esté (como organizador o participante activo).
- Ninguno puede anotarse a una ronda donde esté el otro (`409 CONFLICTO_DE_BLOQUEO`, sin revelar el motivo exacto).
- El perfil del otro devuelve `404`.
- **Pendiente (etapa 5):** qué pasa si ya compartían una ronda futura. Propuesta: la persona bloqueada queda fuera y su lugar se libera.

Se implementa con una sola consulta reutilizable `existeBloqueoEntre(a, b)` y un filtro `NOT EXISTS`
en las consultas de listado.

## Consecuencias
- B no puede deducir fácilmente que fue bloqueado (simplemente deja de ver).
- Las consultas de Explorar llevan un `NOT EXISTS` extra; se cubre con índices en ambas columnas de `bloqueo`.
