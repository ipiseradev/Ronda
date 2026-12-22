# Modelo de datos

Fuente de verdad: `backend/src/main/resources/db/migration/`. Este documento la explica.
Convenciones: ids `UUID`, fechas `TIMESTAMPTZ` (UTC), enums como `VARCHAR` + `CHECK`.

```mermaid
erDiagram
    USUARIO ||--o{ RONDA : organiza
    USUARIO ||--o{ PARTICIPACION : "se anota"
    RONDA   ||--o{ PARTICIPACION : tiene
    PARTICIPACION ||--o{ APORTE : lleva
    LUGAR   ||--o{ RONDA : "se hace en"
    RONDA   ||--o{ MENSAJE : chat
    USUARIO ||--o{ MENSAJE : escribe
    USUARIO ||--o{ BLOQUEO : bloquea
    USUARIO ||--o{ REPORTE : reporta
    USUARIO ||--o{ REFRESH_TOKEN : tiene
```

## Entidades

| Tabla | Campos clave | Notas |
|---|---|---|
| `usuario` | email (único), password_hash, nombre_visible, fecha_nacimiento, bio, foto_url, rol, estado | **Sin campos de ubicación.** |
| `refresh_token` | usuario_id, token_hash (único), expira_en, revocado | Solo hash. |
| `lugar` | nombre, direccion, barrio, ciudad, lat, lng, tipo, estado, propuesto_por, revisado_por | Solo `APROBADO` se usa en rondas. |
| `ronda` | organizador_id, lugar_id, titulo, descripcion, inicio, duracion_min, cupo_maximo, cupo_ocupado, estado, chat_cierra_en, version | |
| `participacion` | ronda_id, usuario_id, rol (ORGANIZADOR/PARTICIPANTE), estado (ACTIVA/CANCELADA) | El organizador también tiene participación. |
| `aporte` | participacion_id, categoria (YERBA/TERMO/MATE/COMIDA/OTRO), descripcion | Qué lleva cada uno. |
| `mensaje` | ronda_id, autor_id, contenido (≤1000) | |
| `bloqueo` | bloqueador_id, bloqueado_id | PK compuesta. |
| `reporte` | reportante_id, usuario_reportado_id, ronda_id?, mensaje_id?, motivo, detalle, estado, revisado_por | |

## Reglas y dónde se garantizan

| Regla | Base de datos | Backend |
|---|---|---|
| Solo mayores de 18 | `fecha_nacimiento NOT NULL` | Registro valida edad ≥ 18 con `Period` y un `Clock` inyectable → `MENOR_DE_EDAD` |
| Solo lugares públicos aprobados | FK `ronda.lugar_id` | Crear/editar ronda exige `lugar.estado = 'APROBADO'` → `LUGAR_NO_APROBADO` |
| Cupo de 4 a 10 | `CHECK (cupo_maximo BETWEEN 4 AND 10)` | Validación del DTO |
| Sin sobreventa | `CHECK (cupo_ocupado <= cupo_maximo)` + índice único parcial | Update condicional atómico ([ADR 0003](adr/0003-cupo-sin-sobreventa.md)) |
| Solo participantes leen el chat | — | Chequeo de participación `ACTIVA` en cada lectura/escritura |
| El chat se cierra | `ronda.chat_cierra_en` (`CHECK > inicio`) | Escritura rechazada después del cierre → `CHAT_CERRADO`; queda solo lectura |
| Bloqueos | PK + índices en ambas columnas | Filtro bidireccional ([ADR 0005](adr/0005-bloqueos-y-visibilidad.md)) |
| Nunca exponer ubicación de usuario | `usuario` sin ubicación | Coordenadas solo de lugares; lat/lng de búsqueda no se guardan ([ADR 0004](adr/0004-privacidad-de-ubicacion.md)) |

## Tareas automáticas
- Cada 5 minutos, las rondas `ABIERTA` cuyo horario terminó pasan a `FINALIZADA`.
- Una vez por día se borran los refresh tokens vencidos.

## Valores por defecto a confirmar
- `chat_cierra_en` = `inicio + duracion_min + 24 h`.
- `duracion_min` entre 30 y 480.
- La ronda se considera "confirmada" cuando `cupo_ocupado >= 4`.
