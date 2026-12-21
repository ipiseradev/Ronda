# Cómo contribuir

## Flujo de trabajo

1. Creá una rama desde `main`: `feat/explorar-lista`, `fix/cupo-concurrencia`, `docs/api-chat`.
2. Commits con [Conventional Commits](https://www.conventionalcommits.org/es/):
   `feat(backend): ...`, `fix(mobile): ...`, `docs: ...`, `chore: ...`, `ci: ...`, `test: ...`.
3. Abrí un pull request contra `main`. El CI (backend + mobile) tiene que pasar.

## Convenciones

- **Organización por funcionalidad:** `auth`, `rondas`, `chat`, `perfil`, `moderacion`.
  - Backend: `app.ronda.<módulo>.{controller,service,repository,dto,domain}`. Un módulo no usa el `repository` de otro; pasa por su `service`.
  - Mobile: pantallas en `src/features/<módulo>/screens`. `src/app/` solo tiene rutas que reexportan.
- **API:** nunca exponer entidades JPA, siempre DTOs (records).
- **Base de datos:** todo cambio va en una migración Flyway nueva (`V<n>__descripcion.sql`). Nunca editar una migración ya aplicada.
  Los datos de prueba van en `backend/src/main/resources/db/dev/` y solo se cargan con el perfil `dev`.
- **Secretos:** solo en `.env` (ignorado por git). Toda variable nueva se documenta en `.env.example`.
- **Mobile:** instalar dependencias con `npx expo install <paquete>`, no con `npm install`, para respetar las versiones del SDK.

## Checks locales

```powershell
cd backend; .\mvnw.cmd verify      # necesita Docker (Testcontainers)
cd mobile;  npm run typecheck
```
