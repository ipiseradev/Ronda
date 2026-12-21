-- =============================================================
-- Ronda: esquema inicial (ver docs/modelo-datos.md)
-- Las reglas de negocio que la base puede garantizar viven acá
-- como constraints; el resto se valida en los servicios.
-- =============================================================

-- ---------- Usuarios ----------
-- Regla +18: se valida en el backend (AuthService) a partir de fecha_nacimiento.
-- Regla de privacidad: esta tabla NO tiene ningún campo de ubicación.
CREATE TABLE usuario (
    id                UUID PRIMARY KEY,
    email             VARCHAR(254) NOT NULL UNIQUE,
    password_hash     VARCHAR(100) NOT NULL,
    nombre_visible    VARCHAR(60)  NOT NULL,
    fecha_nacimiento  DATE         NOT NULL,
    bio               VARCHAR(300),
    foto_url          VARCHAR(500),
    rol               VARCHAR(20)  NOT NULL DEFAULT 'USUARIO'
                      CHECK (rol IN ('USUARIO', 'MODERADOR', 'ADMIN')),
    estado            VARCHAR(20)  NOT NULL DEFAULT 'ACTIVO'
                      CHECK (estado IN ('ACTIVO', 'SUSPENDIDO')),
    creado_en         TIMESTAMPTZ  NOT NULL DEFAULT now()
);

CREATE TABLE refresh_token (
    id          UUID PRIMARY KEY,
    usuario_id  UUID         NOT NULL REFERENCES usuario (id) ON DELETE CASCADE,
    token_hash  VARCHAR(100) NOT NULL UNIQUE,
    expira_en   TIMESTAMPTZ  NOT NULL,
    revocado    BOOLEAN      NOT NULL DEFAULT FALSE,
    creado_en   TIMESTAMPTZ  NOT NULL DEFAULT now()
);
CREATE INDEX idx_refresh_token_usuario ON refresh_token (usuario_id);

-- ---------- Lugares públicos (lista aprobada) ----------
CREATE TABLE lugar (
    id             UUID PRIMARY KEY,
    nombre         VARCHAR(120) NOT NULL,
    direccion      VARCHAR(200) NOT NULL,
    barrio         VARCHAR(80),
    ciudad         VARCHAR(80)  NOT NULL,
    lat            NUMERIC(9,6) NOT NULL CHECK (lat BETWEEN -90 AND 90),
    lng            NUMERIC(9,6) NOT NULL CHECK (lng BETWEEN -180 AND 180),
    tipo           VARCHAR(20)  NOT NULL
                   CHECK (tipo IN ('PLAZA', 'PARQUE', 'COSTANERA', 'OTRO')),
    estado         VARCHAR(20)  NOT NULL DEFAULT 'PENDIENTE'
                   CHECK (estado IN ('PENDIENTE', 'APROBADO', 'RECHAZADO')),
    propuesto_por  UUID REFERENCES usuario (id) ON DELETE SET NULL,
    revisado_por   UUID REFERENCES usuario (id) ON DELETE SET NULL,
    creado_en      TIMESTAMPTZ  NOT NULL DEFAULT now()
);
CREATE INDEX idx_lugar_aprobado_coords ON lugar (lat, lng) WHERE estado = 'APROBADO';

-- ---------- Rondas ----------
-- Sin sobreventa: anotarse hace
--   UPDATE ronda SET cupo_ocupado = cupo_ocupado + 1
--   WHERE id = ? AND estado = 'ABIERTA' AND cupo_ocupado < cupo_maximo
-- y el CHECK de abajo es la última barrera.
CREATE TABLE ronda (
    id              UUID PRIMARY KEY,
    organizador_id  UUID         NOT NULL REFERENCES usuario (id),
    lugar_id        UUID         NOT NULL REFERENCES lugar (id),
    titulo          VARCHAR(80)  NOT NULL,
    descripcion     VARCHAR(500),
    inicio          TIMESTAMPTZ  NOT NULL,
    duracion_min    INTEGER      NOT NULL CHECK (duracion_min BETWEEN 30 AND 480),
    cupo_maximo     SMALLINT     NOT NULL CHECK (cupo_maximo BETWEEN 4 AND 10),
    cupo_ocupado    SMALLINT     NOT NULL DEFAULT 0,
    estado          VARCHAR(20)  NOT NULL DEFAULT 'ABIERTA'
                    CHECK (estado IN ('ABIERTA', 'CANCELADA', 'FINALIZADA')),
    chat_cierra_en  TIMESTAMPTZ  NOT NULL,
    version         BIGINT       NOT NULL DEFAULT 0,
    creado_en       TIMESTAMPTZ  NOT NULL DEFAULT now(),
    CONSTRAINT chk_ronda_cupo CHECK (cupo_ocupado BETWEEN 0 AND cupo_maximo),
    CONSTRAINT chk_ronda_chat CHECK (chat_cierra_en > inicio)
);
CREATE INDEX idx_ronda_abierta_inicio ON ronda (inicio) WHERE estado = 'ABIERTA';
CREATE INDEX idx_ronda_lugar ON ronda (lugar_id);
CREATE INDEX idx_ronda_organizador ON ronda (organizador_id);

CREATE TABLE participacion (
    id          UUID PRIMARY KEY,
    ronda_id    UUID        NOT NULL REFERENCES ronda (id) ON DELETE CASCADE,
    usuario_id  UUID        NOT NULL REFERENCES usuario (id),
    rol         VARCHAR(20) NOT NULL CHECK (rol IN ('ORGANIZADOR', 'PARTICIPANTE')),
    estado      VARCHAR(20) NOT NULL DEFAULT 'ACTIVA'
                CHECK (estado IN ('ACTIVA', 'CANCELADA')),
    creado_en   TIMESTAMPTZ NOT NULL DEFAULT now()
);
-- Una sola participación activa por persona y ronda.
CREATE UNIQUE INDEX uq_participacion_activa
    ON participacion (ronda_id, usuario_id) WHERE estado = 'ACTIVA';
CREATE INDEX idx_participacion_usuario ON participacion (usuario_id) WHERE estado = 'ACTIVA';

-- Qué lleva cada uno: cuelga de la participación, así solo aportan los anotados.
CREATE TABLE aporte (
    id                UUID PRIMARY KEY,
    participacion_id  UUID         NOT NULL REFERENCES participacion (id) ON DELETE CASCADE,
    categoria         VARCHAR(20)  NOT NULL
                      CHECK (categoria IN ('YERBA', 'TERMO', 'MATE', 'COMIDA', 'OTRO')),
    descripcion       VARCHAR(120) NOT NULL,
    creado_en         TIMESTAMPTZ  NOT NULL DEFAULT now()
);
CREATE INDEX idx_aporte_participacion ON aporte (participacion_id);

-- ---------- Chat ----------
-- Lectura/escritura solo para participantes activos (servicio);
-- escritura cerrada después de ronda.chat_cierra_en.
CREATE TABLE mensaje (
    id         UUID PRIMARY KEY,
    ronda_id   UUID          NOT NULL REFERENCES ronda (id) ON DELETE CASCADE,
    autor_id   UUID          NOT NULL REFERENCES usuario (id),
    contenido  VARCHAR(1000) NOT NULL CHECK (length(trim(contenido)) > 0),
    creado_en  TIMESTAMPTZ   NOT NULL DEFAULT now()
);
CREATE INDEX idx_mensaje_ronda_fecha ON mensaje (ronda_id, creado_en DESC);

-- ---------- Moderación ----------
CREATE TABLE bloqueo (
    bloqueador_id  UUID        NOT NULL REFERENCES usuario (id) ON DELETE CASCADE,
    bloqueado_id   UUID        NOT NULL REFERENCES usuario (id) ON DELETE CASCADE,
    creado_en      TIMESTAMPTZ NOT NULL DEFAULT now(),
    PRIMARY KEY (bloqueador_id, bloqueado_id),
    CONSTRAINT chk_bloqueo_distintos CHECK (bloqueador_id <> bloqueado_id)
);
-- Para consultar el bloqueo en ambas direcciones.
CREATE INDEX idx_bloqueo_bloqueado ON bloqueo (bloqueado_id);

CREATE TABLE reporte (
    id                    UUID PRIMARY KEY,
    reportante_id         UUID        NOT NULL REFERENCES usuario (id),
    usuario_reportado_id  UUID        NOT NULL REFERENCES usuario (id),
    ronda_id              UUID REFERENCES ronda (id) ON DELETE SET NULL,
    mensaje_id            UUID REFERENCES mensaje (id) ON DELETE SET NULL,
    motivo                VARCHAR(30) NOT NULL
                          CHECK (motivo IN ('ACOSO', 'CONDUCTA_INAPROPIADA', 'SPAM',
                                            'PERFIL_FALSO', 'MENOR_DE_EDAD', 'OTRO')),
    detalle               VARCHAR(1000),
    estado                VARCHAR(20) NOT NULL DEFAULT 'ABIERTO'
                          CHECK (estado IN ('ABIERTO', 'EN_REVISION', 'RESUELTO', 'DESCARTADO')),
    revisado_por          UUID REFERENCES usuario (id) ON DELETE SET NULL,
    creado_en             TIMESTAMPTZ NOT NULL DEFAULT now(),
    CONSTRAINT chk_reporte_distintos CHECK (reportante_id <> usuario_reportado_id)
);
CREATE INDEX idx_reporte_estado ON reporte (estado, creado_en);
