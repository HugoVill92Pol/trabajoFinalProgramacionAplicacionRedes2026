-- =====================================================================
-- V1: esquema inicial del sistema de biblioteca
-- =====================================================================

-- ---------- Seguridad: usuarios y roles ----------
CREATE TABLE rol (
    id_rol      BIGSERIAL PRIMARY KEY,
    nombre      VARCHAR(30)  NOT NULL UNIQUE,
    descripcion VARCHAR(200) NOT NULL
);

CREATE TABLE usuario (
    id_usuario     BIGSERIAL PRIMARY KEY,
    nombre_usuario VARCHAR(50)  NOT NULL UNIQUE,
    contrasena     VARCHAR(100) NOT NULL,          -- hash BCrypt
    nombre         VARCHAR(80)  NOT NULL,
    apellido       VARCHAR(80)  NOT NULL,
    email          VARCHAR(120) NOT NULL UNIQUE,
    activo         BOOLEAN      NOT NULL DEFAULT TRUE
);

-- Relación N:M entre usuario y rol
CREATE TABLE usuario_rol (
    id_usuario BIGINT NOT NULL REFERENCES usuario (id_usuario) ON DELETE CASCADE,
    id_rol     BIGINT NOT NULL REFERENCES rol (id_rol),
    PRIMARY KEY (id_usuario, id_rol)
);

-- ---------- Membresías ----------
CREATE SEQUENCE lector_numero_socio_seq START 1000;

CREATE TABLE lector (
    id_lector    BIGSERIAL PRIMARY KEY,
    numero_socio VARCHAR(20)  NOT NULL UNIQUE,
    nombre       VARCHAR(80)  NOT NULL,
    apellido     VARCHAR(80)  NOT NULL,
    documento    VARCHAR(20)  NOT NULL UNIQUE,
    email        VARCHAR(120),
    telefono     VARCHAR(30),
    fecha_alta   DATE         NOT NULL,
    activo       BOOLEAN      NOT NULL DEFAULT TRUE
);

CREATE TABLE plan (
    id_plan        BIGSERIAL PRIMARY KEY,
    nombre         VARCHAR(50)    NOT NULL UNIQUE,
    precio_mensual NUMERIC(12, 2) NOT NULL CHECK (precio_mensual > 0),
    max_libros     INTEGER        NOT NULL CHECK (max_libros > 0),
    dias_prestamo  INTEGER        NOT NULL CHECK (dias_prestamo > 0),
    multa_por_dia  NUMERIC(12, 2) NOT NULL CHECK (multa_por_dia >= 0),
    activo         BOOLEAN        NOT NULL DEFAULT TRUE
);

CREATE TABLE suscripcion (
    id_suscripcion    BIGSERIAL PRIMARY KEY,
    id_lector         BIGINT      NOT NULL REFERENCES lector (id_lector),
    id_plan           BIGINT      NOT NULL REFERENCES plan (id_plan),
    fecha_inicio      DATE        NOT NULL,
    fecha_vencimiento DATE        NOT NULL,
    estado            VARCHAR(20) NOT NULL CHECK (estado IN ('ACTIVA', 'CANCELADA'))
);

-- Un lector puede tener como máximo una suscripción ACTIVA
CREATE UNIQUE INDEX ux_suscripcion_activa_por_lector
    ON suscripcion (id_lector) WHERE estado = 'ACTIVA';

CREATE TABLE pago (
    id_pago        BIGSERIAL PRIMARY KEY,
    id_suscripcion BIGINT         NOT NULL REFERENCES suscripcion (id_suscripcion),
    fecha_pago     DATE           NOT NULL,
    meses          INTEGER        NOT NULL CHECK (meses BETWEEN 1 AND 12),
    monto          NUMERIC(12, 2) NOT NULL CHECK (monto > 0),
    medio_pago     VARCHAR(20)    NOT NULL CHECK (medio_pago IN ('EFECTIVO', 'TARJETA', 'TRANSFERENCIA'))
);

-- ---------- Inventario ----------
CREATE TABLE libro (
    id_libro          BIGSERIAL PRIMARY KEY,
    isbn              VARCHAR(20)   NOT NULL UNIQUE,
    titulo            VARCHAR(200)  NOT NULL,
    autor             VARCHAR(150)  NOT NULL,
    editorial         VARCHAR(100),
    anio_publicacion  INTEGER,
    genero            VARCHAR(50),
    idioma            VARCHAR(30),
    clasificacion_cdd NUMERIC(6, 3) NOT NULL CHECK (clasificacion_cdd BETWEEN 0 AND 999.999),
    altura            NUMERIC(6, 2) NOT NULL CHECK (altura > 0),
    profundidad       NUMERIC(6, 2) NOT NULL CHECK (profundidad > 0),
    grosor            NUMERIC(6, 2) NOT NULL CHECK (grosor > 0),
    stock_minimo      INTEGER       NOT NULL DEFAULT 0 CHECK (stock_minimo >= 0)
);

CREATE TABLE bloque (
    id_bloque        BIGSERIAL PRIMARY KEY,
    codigo           VARCHAR(10)   NOT NULL UNIQUE,
    ubicacion        VARCHAR(150)  NOT NULL,
    cdd_inicio       NUMERIC(6, 3) NOT NULL CHECK (cdd_inicio BETWEEN 0 AND 999.999),
    cdd_fin          NUMERIC(6, 3) NOT NULL CHECK (cdd_fin BETWEEN 0 AND 999.999),
    cantidad_filas   INTEGER       NOT NULL CHECK (cantidad_filas > 0),
    anchura_fila     NUMERIC(6, 2) NOT NULL CHECK (anchura_fila > 0),
    altura_fila      NUMERIC(6, 2) NOT NULL CHECK (altura_fila > 0),
    profundidad_fila NUMERIC(6, 2) NOT NULL CHECK (profundidad_fila > 0),
    activo           BOOLEAN       NOT NULL DEFAULT TRUE,
    CHECK (cdd_fin >= cdd_inicio)
);

CREATE SEQUENCE ejemplar_codigo_seq START 1;

CREATE TABLE ejemplar (
    id_ejemplar       BIGSERIAL PRIMARY KEY,
    codigo            VARCHAR(20) NOT NULL UNIQUE,
    id_libro          BIGINT      NOT NULL REFERENCES libro (id_libro),
    id_bloque         BIGINT REFERENCES bloque (id_bloque),
    fila              INTEGER,
    estado            VARCHAR(25) NOT NULL CHECK (estado IN
                          ('PENDIENTE_UBICACION', 'DISPONIBLE', 'PRESTADO', 'DANADO', 'RETIRADO')),
    motivo_sin_ubicar VARCHAR(25) CHECK (motivo_sin_ubicar IN
                          ('SIN_BLOQUE_PARA_CDD', 'SUPERA_ALTURA', 'SUPERA_PROFUNDIDAD', 'SIN_ESPACIO')),
    fecha_ingreso     DATE        NOT NULL,
    -- bloque y fila van juntos: o están los dos o ninguno
    CHECK ((id_bloque IS NULL) = (fila IS NULL))
);

CREATE INDEX ix_ejemplar_libro ON ejemplar (id_libro);
CREATE INDEX ix_ejemplar_bloque ON ejemplar (id_bloque);
CREATE INDEX ix_ejemplar_estado ON ejemplar (estado);

-- ---------- Préstamos ----------
CREATE TABLE prestamo (
    id_prestamo               BIGSERIAL PRIMARY KEY,
    id_lector                 BIGINT         NOT NULL REFERENCES lector (id_lector),
    id_ejemplar               BIGINT         NOT NULL REFERENCES ejemplar (id_ejemplar),
    fecha_prestamo            DATE           NOT NULL,
    fecha_devolucion_prevista DATE           NOT NULL,
    fecha_devolucion_real     DATE,
    multa_por_dia             NUMERIC(12, 2) NOT NULL,
    multa                     NUMERIC(12, 2) NOT NULL DEFAULT 0,
    estado                    VARCHAR(20)    NOT NULL CHECK (estado IN ('ACTIVO', 'DEVUELTO'))
);

CREATE INDEX ix_prestamo_lector ON prestamo (id_lector);
CREATE INDEX ix_prestamo_estado ON prestamo (estado);
