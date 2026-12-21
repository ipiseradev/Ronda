## Qué cambia

<!-- Resumen corto del cambio y por qué. -->

## Cómo probarlo

1.

## Checklist

- [ ] Backend: `.\mvnw.cmd verify` pasa
- [ ] Mobile: `npm run typecheck` pasa
- [ ] Si cambia el esquema: migración Flyway nueva (nunca editar una ya aplicada)
- [ ] Si cambia la API: `docs/api.md` actualizado
- [ ] Si es una decisión de arquitectura: ADR nuevo en `docs/adr/`
- [ ] Sin secretos ni `.env` en el diff
