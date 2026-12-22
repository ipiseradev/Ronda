# API REST

Base: `/api/v1` · JSON · Autenticación: `Authorization: Bearer <access token>` salvo donde se indica.
Estado actual: **todo lo que figura acá está implementado.**

## Errores
Formato `application/problem+json` (RFC 9457) con un campo `codigo` de negocio:

| HTTP | `codigo` |
|---|---|
| 400 | `VALIDACION` (con `errores`: campo → mensaje), `MENOR_DE_EDAD`, `LUGAR_NO_APROBADO` |
| 401 | `NO_AUTENTICADO`, `CREDENCIALES_INVALIDAS` |
| 403 | `NO_PARTICIPANTE`, `CHAT_CERRADO`, `SOLO_ORGANIZADOR`, `CUENTA_SUSPENDIDA`, `SIN_PERMISO` |
| 404 | `NO_ENCONTRADO` (también cuando hay bloqueo) |
| 409 | `RONDA_LLENA`, `YA_ANOTADO`, `CONFLICTO_DE_BLOQUEO`, `EMAIL_EN_USO`, `RONDA_NO_DISPONIBLE` (empezó o se canceló), `CUPO_MENOR_A_ANOTADOS`, `ORGANIZADOR_NO_PUEDE_BAJARSE`, `CONFLICTO` |
| 429 | `DEMASIADAS_SOLICITUDES` (con `Retry-After`) |
| 500 | `ERROR_INTERNO` |

## Endpoints

### Auth (públicos)
| Método | Ruta | Descripción |
|---|---|---|
| POST | `/auth/registro` | Alta. Valida +18 en el backend. |
| POST | `/auth/login` | Devuelve access + refresh token. |
| POST | `/auth/refresh` | Rota el refresh token. |
| POST | `/auth/logout` | Revoca el refresh token. |

- Registro: `{email, password (8 a 72), nombreVisible, fechaNacimiento}`. Login: `{email, password}`. Refresh y logout: `{refreshToken}`.
- Registro, login y refresh responden `{accessToken, refreshToken, tipo, expiraEnSegundos}`.
- Cada refresh token sirve una sola vez. Reusar uno viejo cierra **todas** las sesiones de la cuenta, así que la app no debe lanzar dos refresh a la vez.
- Límite: 20 pedidos por minuto por IP (`LIMITE_AUTH_POR_MINUTO`).

### Perfil
| Método | Ruta | Descripción |
|---|---|---|
| GET | `/me` | Perfil propio. |
| PATCH | `/me` | Editar `nombreVisible`, `bio`, `fotoUrl` (https). Lo ausente no cambia; `bio` o `fotoUrl` vacíos se borran. |
| GET | `/usuarios/{id}` | Perfil público (nombre, foto, bio). `404` si hay bloqueo. |

### Rondas y lugares
| Método | Ruta | Descripción |
|---|---|---|
| GET | `/rondas?lat&lng&radioKm&desde&hasta` | Explorar. **Público**; con token, excluye bloqueos. Sin `desde`, arranca ahora. `lat`/`lng` no se guardan. Distancia en pasos de 500 m. Hasta 100 resultados. |
| GET | `/rondas/{id}` | Detalle: lugar, participantes (nombre + foto), aportes, cupo. Si no está abierta, solo la ven sus participantes. |
| POST | `/rondas` | Armar ronda (organizador queda anotado). `{lugarId, titulo, descripcion?, inicio, duracionMin, cupoMaximo}` |
| PATCH | `/rondas/{id}` | Editar (solo organizador, sin bajar el cupo debajo de los anotados). |
| POST | `/rondas/{id}/cancelar` | Cancelar (solo organizador). |
| GET | `/me/rondas?tipo=proximas\|pasadas\|organizadas` | Mis rondas. `proximas` (por defecto) incluye las que están en curso y las canceladas que no pasaron. |
| GET | `/lugares?ciudad=` | Lugares aprobados. |
| POST | `/lugares` | Proponer un lugar (queda `PENDIENTE`). `{nombre, direccion, barrio?, ciudad, lat, lng, tipo}` |

### Participación y aportes
| Método | Ruta | Descripción |
|---|---|---|
| POST | `/rondas/{id}/participaciones` | Anotarse. `409 RONDA_LLENA` si no hay lugar. |
| DELETE | `/rondas/{id}/participaciones/me` | Bajarse. El organizador no puede: tiene que cancelar. |
| GET | `/rondas/{id}/aportes` | Qué lleva cada uno. |
| POST | `/rondas/{id}/aportes` | Agregar aporte (solo anotados). `{categoria, descripcion}` |
| DELETE | `/rondas/{id}/aportes/{aporteId}` | Quitar aporte propio. |

### Chat
| Método | Ruta | Descripción |
|---|---|---|
| GET | `/me/chats` | Chats de mis rondas, con último mensaje. |
| GET | `/rondas/{id}/mensajes?antesDe&limite` | Historial, del más nuevo al más viejo (solo participantes). `antesDe` es el id del mensaje más viejo ya recibido; `limite` de 1 a 100 (50). |
| POST | `/rondas/{id}/mensajes` | Enviar `{contenido}` (solo participantes, antes de `chat_cierra_en`). Hasta 30 por minuto. |

**Tiempo real** (STOMP sobre WebSocket, solo recepción; se envía por REST):
1. Conectar a `ws://<host>/ws` con el header STOMP `Authorization: Bearer <access token>` en el `CONNECT`.
2. Suscribirse a `/user/queue/mensajes`. Es la única suscripción permitida y trae los mensajes de todas mis rondas, con el mismo formato que el historial (usar `rondaId`).

Al reconectar, pedir el historial: lo que llegó sin conexión no se reenvía.

### Moderación
| Método | Ruta | Descripción |
|---|---|---|
| POST | `/reportes` | Reportar usuario. `{usuarioReportadoId, motivo, detalle?, rondaId?, mensajeId?}` |
| POST | `/bloqueos` | Bloquear usuario `{usuarioId}`. Los separa en las rondas futuras que comparten ([ADR 0005](adr/0005-bloqueos-y-visibilidad.md)). |
| DELETE | `/bloqueos/{usuarioId}` | Desbloquear. |
| GET | `/me/bloqueos` | Mis bloqueos. |
| GET | `/moderacion/reportes?estado=` | Solo MODERADOR/ADMIN. |
| PATCH | `/moderacion/reportes/{id}` | Cambiar estado `{estado}`. |
| GET | `/moderacion/lugares?estado=` | Lugares por estado (`PENDIENTE` por defecto). |
| PATCH | `/moderacion/lugares/{id}` | Aprobar o rechazar lugar `{estado}`. |
| POST | `/moderacion/usuarios/{id}/suspender` | Suspender usuario: revoca sus tokens, cancela las rondas futuras que organiza y lo saca del resto. |
| POST | `/moderacion/usuarios/{id}/reactivar` | Levantar la suspensión. |

A moderadores y admins solo los suspende un `ADMIN`. El primer `ADMIN` se asigna en la base:
`UPDATE usuario SET rol = 'ADMIN' WHERE email = '...';` (tiene que volver a iniciar sesión).

### Operación
| Método | Ruta | Descripción |
|---|---|---|
| GET | `/actuator/health` | Público. |
