-- Seguridad y acceso
CREATE TABLE usuarios (
                          id          UUID PRIMARY KEY DEFAULT gen_random_uuid(),
                          correo      VARCHAR(254) NOT NULL UNIQUE,
                          clave_hash  VARCHAR(100) NOT NULL,
                          nombre      VARCHAR(80)  NOT NULL,
                          apellido    VARCHAR(80)  NOT NULL,
                          estado      VARCHAR(20)  NOT NULL DEFAULT 'ACTIVO'
                              CHECK (estado IN ('ACTIVO', 'BLOQUEADO')),
                          creado_en   TIMESTAMPTZ  NOT NULL DEFAULT now()
);

CREATE TABLE roles (
                       id          UUID PRIMARY KEY DEFAULT gen_random_uuid(),
                       nombre      VARCHAR(30)  NOT NULL UNIQUE,
                       descripcion VARCHAR(150)
);

CREATE TABLE permisos (
                          id       UUID PRIMARY KEY DEFAULT gen_random_uuid(),
                          recurso  VARCHAR(40) NOT NULL,
                          accion   VARCHAR(20) NOT NULL
                              CHECK (accion IN ('CREAR', 'LEER', 'ACTUALIZAR', 'ELIMINAR')),
                          UNIQUE (recurso, accion)
);

CREATE TABLE usuarios_roles (
                                usuario_id UUID NOT NULL REFERENCES usuarios (id),
                                rol_id     UUID NOT NULL REFERENCES roles (id),
                                PRIMARY KEY (usuario_id, rol_id)
);

CREATE TABLE roles_permisos (
                                rol_id     UUID NOT NULL REFERENCES roles (id),
                                permiso_id UUID NOT NULL REFERENCES permisos (id),
                                PRIMARY KEY (rol_id, permiso_id)
);

-- Sesiones y trazabilidad
CREATE TABLE tokens_refresco (
                                 id          UUID PRIMARY KEY DEFAULT gen_random_uuid(),
                                 usuario_id  UUID         NOT NULL REFERENCES usuarios (id),
                                 token_hash  VARCHAR(64)  NOT NULL UNIQUE,
                                 dispositivo VARCHAR(255),
                                 expira_en   TIMESTAMPTZ  NOT NULL,
                                 revocado_en TIMESTAMPTZ,
                                 creado_en   TIMESTAMPTZ  NOT NULL DEFAULT now()
);
CREATE INDEX idx_tokens_refresco_usuario ON tokens_refresco (usuario_id);

CREATE TABLE auditorias (
                            id         UUID PRIMARY KEY DEFAULT gen_random_uuid(),
                            usuario_id UUID REFERENCES usuarios (id),
                            accion     VARCHAR(30) NOT NULL
                                CHECK (accion IN ('LOGIN', 'LOGOUT', 'LOGIN_FALLIDO', 'REFRESCO',
                                                  'CAMBIO_CLAVE', 'BLOQUEO')),
                            ip         VARCHAR(45),
                            fecha      TIMESTAMPTZ NOT NULL DEFAULT now()
);
-- Acelera el conteo de intentos fallidos recientes (RNF-15)
CREATE INDEX idx_auditorias_usuario_accion_fecha ON auditorias (usuario_id, accion, fecha);

-- Dominio financiero
CREATE TABLE cuentas (
                         id            UUID PRIMARY KEY DEFAULT gen_random_uuid(),
                         usuario_id    UUID          NOT NULL REFERENCES usuarios (id),
                         nombre        VARCHAR(60)   NOT NULL,
                         tipo          VARCHAR(20)   NOT NULL
                             CHECK (tipo IN ('EFECTIVO', 'DEBITO', 'AHORROS', 'TARJETA_CREDITO')),
                         saldo_inicial NUMERIC(12,2) NOT NULL DEFAULT 0,
                         creado_en     TIMESTAMPTZ   NOT NULL DEFAULT now()
);
CREATE INDEX idx_cuentas_usuario ON cuentas (usuario_id);

CREATE TABLE categorias (
                            id         UUID PRIMARY KEY DEFAULT gen_random_uuid(),
                            usuario_id UUID        NOT NULL REFERENCES usuarios (id),
                            nombre     VARCHAR(60) NOT NULL,
                            tipo       VARCHAR(10) NOT NULL CHECK (tipo IN ('INGRESO', 'GASTO'))
);
CREATE INDEX idx_categorias_usuario ON categorias (usuario_id);

CREATE TABLE pagos_recurrentes (
                                   id            UUID PRIMARY KEY DEFAULT gen_random_uuid(),
                                   cuenta_id     UUID          NOT NULL REFERENCES cuentas (id),
                                   categoria_id  UUID          NOT NULL REFERENCES categorias (id),
                                   nombre        VARCHAR(80)   NOT NULL,
                                   monto         NUMERIC(12,2) NOT NULL CHECK (monto > 0),
                                   frecuencia    VARCHAR(10)   NOT NULL
                                       CHECK (frecuencia IN ('SEMANAL', 'QUINCENAL', 'MENSUAL')),
                                   proxima_fecha DATE          NOT NULL,
                                   estado        VARCHAR(12)   NOT NULL DEFAULT 'ACTIVO'
                                       CHECK (estado IN ('ACTIVO', 'PAUSADO', 'FINALIZADO'))
);
CREATE INDEX idx_pagos_recurrentes_cuenta ON pagos_recurrentes (cuenta_id);

CREATE TABLE movimientos (
                             id                 UUID PRIMARY KEY DEFAULT gen_random_uuid(),
                             cuenta_id          UUID          NOT NULL REFERENCES cuentas (id),
                             categoria_id       UUID          NOT NULL REFERENCES categorias (id),
                             pago_recurrente_id UUID          REFERENCES pagos_recurrentes (id),
                             monto              NUMERIC(12,2) NOT NULL CHECK (monto > 0),
                             fecha              DATE          NOT NULL,
                             descripcion        VARCHAR(255),
                             creado_en          TIMESTAMPTZ   NOT NULL DEFAULT now(),
                             anulado_en         TIMESTAMPTZ
);
CREATE INDEX idx_movimientos_cuenta_fecha ON movimientos (cuenta_id, fecha);