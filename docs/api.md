# API REST

Base: `/api/v1` · JSON · Autenticación: `Authorization: Bearer <access token>` salvo donde se indica.
Estado actual: **solo `/actuator/health` está implementado.** El resto es el contrato propuesto.

## Errores
Formato `application/problem+json` (RFC 9457) con un campo `codigo` de negocio:

| HTTP | `codigo` |
|---|---|
| 400 | `VALIDACION`, `MENOR_DE_EDAD`, `LUGAR_NO_APROBADO` |
| 401 | `NO_AUTENTICADO` |
| 403 | `NO_PARTICIPANTE`, `CHAT_CERRADO`, `SOLO_ORGANIZADOR` |
| 404 | `NO_ENCONTRADO` (también cuando hay bloqueo) |
| 409 | `RONDA_LLENA`, `YA_ANOTADO`, `CONFLICTO_DE_BLOQUEO`, `EMAIL_EN_USO` |

## Endpoints

### Auth (públicos)
| Método | Ruta | Descripción |
|---|---|---|
| POST | `/auth/registro` | Alta. Valida +18 en el backend. |
| POST | `/auth/login` | Devuelve access + refresh token. |
| POST | `/auth/refresh` | Rota el refresh token. |
| POST | `/auth/logout` | Revoca el refresh token. |

### Perfil
| Método | Ruta | Descripción |
|---|---|---|
| GET | `/me` | Perfil propio. |
| PATCH | `/me` | Editar nombre visible, bio, foto. |
| GET | `/usuarios/{id}` | Perfil público (nombre, foto, bio). `404` si hay bloqueo. |

### Rondas y lugares
| Método | Ruta | Descripción |
|---|---|---|
| GET | `/rondas?lat&lng&radioKm&desde&hasta` | Explorar. `lat`/`lng` no se guardan. Excluye bloqueos. Distancia redondeada. |
| GET | `/rondas/{id}` | Detalle: lugar, participantes (nombre + foto), aportes, cupo. |
| POST | `/rondas` | Armar ronda (organizador queda anotado). |
| PATCH | `/rondas/{id}` | Editar (solo organizador, sin bajar el cupo debajo de los anotados). |
| POST | `/rondas/{id}/cancelar` | Cancelar (solo organizador). |
| GET | `/me/rondas?tipo=proximas\|pasadas\|organizadas` | Mis rondas. |
| GET | `/lugares?ciudad=` | Lugares aprobados. |
| POST | `/lugares` | Proponer un lugar (queda `PENDIENTE`). |

### Participación y aportes
| Método | Ruta | Descripción |
|---|---|---|
| POST | `/rondas/{id}/participaciones` | Anotarse. `409 RONDA_LLENA` si no hay lugar. |
| DELETE | `/rondas/{id}/participaciones/me` | Bajarse. |
| GET | `/rondas/{id}/aportes` | Qué lleva cada uno. |
| POST | `/rondas/{id}/aportes` | Agregar aporte (solo anotados). |
| DELETE | `/rondas/{id}/aportes/{aporteId}` | Quitar aporte propio. |

### Chat
| Método | Ruta | Descripción |
|---|---|---|
| GET | `/me/chats` | Chats de mis rondas, con último mensaje. |
| GET | `/rondas/{id}/mensajes?antesDe&limite` | Historial paginado (solo participantes). |
| POST | `/rondas/{id}/mensajes` | Enviar (solo participantes, antes de `chat_cierra_en`). |

Tiempo real (WebSocket/STOMP) se agrega en la etapa de chat; los permisos son los mismos.

### Moderación
| Método | Ruta | Descripción |
|---|---|---|
| POST | `/reportes` | Reportar usuario (opcionalmente con ronda o mensaje). |
| POST | `/bloqueos` | Bloquear usuario. |
| DELETE | `/bloqueos/{usuarioId}` | Desbloquear. |
| GET | `/me/bloqueos` | Mis bloqueos. |
| GET | `/moderacion/reportes?estado=` | Solo MODERADOR/ADMIN. |
| PATCH | `/moderacion/reportes/{id}` | Cambiar estado. |
| PATCH | `/moderacion/lugares/{id}` | Aprobar o rechazar lugar. |
| POST | `/moderacion/usuarios/{id}/suspender` | Suspender usuario (revoca sus tokens). |

### Operación
| Método | Ruta | Descripción |
|---|---|---|
| GET | `/actuator/health` | Público. ✅ implementado. |
