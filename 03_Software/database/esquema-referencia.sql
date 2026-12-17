-- ============================================================================
-- The Bear · Sistema de cafetería — Esquema relacional de REFERENCIA (modelo lógico, 3FN)
--
-- La versión 1.0.0 guarda los datos en archivos JSON (ver README.md de esta carpeta).
-- Este script documenta el modelo lógico y prepara la migración planeada para la versión 2.0.0.
-- SQL estándar; probado con SQLite 3 (sqlite3 thebear.db < esquema-referencia.sql).
-- ============================================================================

CREATE TABLE empleado (
  usuario          VARCHAR(40)  PRIMARY KEY,
  nombre           VARCHAR(80)  NOT NULL,
  rol              VARCHAR(10)  NOT NULL CHECK (rol IN ('BARISTA', 'GERENTE')),
  hash_contrasena  VARCHAR(120) NOT NULL
);

CREATE TABLE cliente (
  id               CHAR(6)      PRIMARY KEY CHECK (id LIKE 'C-____'),
  nombre           VARCHAR(80)  NOT NULL,
  correo           VARCHAR(120) NOT NULL UNIQUE,
  telefono         VARCHAR(13),                         -- opcional (SC-07)
  hash_contrasena  VARCHAR(120) NOT NULL,
  puntos           INTEGER      NOT NULL DEFAULT 0 CHECK (puntos >= 0)
);

CREATE TABLE producto (
  id               CHAR(4)      PRIMARY KEY,
  nombre           VARCHAR(60)  NOT NULL,
  categoria        VARCHAR(10)  NOT NULL CHECK (categoria IN ('BEBIDA', 'ALIMENTO')),
  precio_centavos  INTEGER      NOT NULL CHECK (precio_centavos > 0),
  disponible       BOOLEAN      NOT NULL DEFAULT TRUE
);

CREATE TABLE extra (
  codigo           VARCHAR(20)  PRIMARY KEY,
  precio_centavos  INTEGER      NOT NULL CHECK (precio_centavos > 0)
);

CREATE TABLE pedido (
  id                    CHAR(6)     PRIMARY KEY CHECK (id LIKE 'P-____'),
  cliente_id            CHAR(6)     REFERENCES cliente (id),
  nombre_cliente        VARCHAR(80) NOT NULL,
  para_llevar           BOOLEAN     NOT NULL,
  subtotal_centavos     INTEGER     NOT NULL,
  descuento_porcentaje  SMALLINT    NOT NULL CHECK (descuento_porcentaje IN (0, 5, 10)),
  descuento_centavos    INTEGER     NOT NULL,
  total_centavos        INTEGER     NOT NULL,
  creado                TIMESTAMP   NOT NULL,
  puntos_otorgados      INTEGER     NOT NULL DEFAULT 0
);

CREATE TABLE linea_pedido (
  pedido_id                 CHAR(6)      NOT NULL REFERENCES pedido (id),
  numero                    SMALLINT     NOT NULL CHECK (numero BETWEEN 1 AND 20),
  producto_id               CHAR(4)      NOT NULL REFERENCES producto (id),
  descripcion               VARCHAR(200) NOT NULL,
  cantidad                  SMALLINT     NOT NULL CHECK (cantidad BETWEEN 1 AND 10),
  precio_unitario_centavos  INTEGER      NOT NULL,
  PRIMARY KEY (pedido_id, numero)
);

CREATE TABLE linea_extra (
  pedido_id     CHAR(6)     NOT NULL,
  numero        SMALLINT    NOT NULL,
  extra_codigo  VARCHAR(20) NOT NULL REFERENCES extra (codigo),
  PRIMARY KEY (pedido_id, numero, extra_codigo),
  FOREIGN KEY (pedido_id, numero) REFERENCES linea_pedido (pedido_id, numero)
);

CREATE TABLE cambio_estado (
  pedido_id  CHAR(6)     NOT NULL REFERENCES pedido (id),
  secuencia  SMALLINT    NOT NULL,
  estado     VARCHAR(15) NOT NULL CHECK (estado IN ('RECIBIDO', 'EN_PREPARACION', 'LISTO', 'ENTREGADO', 'CANCELADO')),
  momento    TIMESTAMP   NOT NULL,
  PRIMARY KEY (pedido_id, secuencia)
);

CREATE INDEX idx_pedido_creado ON pedido (creado);
CREATE INDEX idx_pedido_cliente ON pedido (cliente_id);
