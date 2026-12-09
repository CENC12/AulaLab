-- =====================================================================
-- AulaLab - Base de datos (MySQL 8)
-- Crea la base de datos aulalab, sus tablas y datos ficticios de prueba.
-- =====================================================================

DROP DATABASE IF EXISTS aulalab;
CREATE DATABASE aulalab CHARACTER SET utf8mb4 COLLATE utf8mb4_spanish_ci;
USE aulalab;

-- Instituciones que solicitan talleres (una institución tiene 0..N solicitudes)
CREATE TABLE institucion (
    codigo  VARCHAR(8)    NOT NULL,
    nombre  VARCHAR(100)  NOT NULL,
    correo  VARCHAR(100)  NOT NULL,
    CONSTRAINT pk_institucion PRIMARY KEY (codigo),
    CONSTRAINT ck_institucion_codigo CHECK (codigo REGEXP '^ENT-[0-9]{4}$')
);

-- Catálogo de tipos de taller
CREATE TABLE tipo_taller (
    id_tipo      INT          NOT NULL,
    descripcion  VARCHAR(20)  NOT NULL,
    CONSTRAINT pk_tipo_taller PRIMARY KEY (id_tipo),
    CONSTRAINT uq_tipo_taller_descripcion UNIQUE (descripcion)
);

-- Solicitudes de taller (cada solicitud pertenece a exactamente una institución).
-- participantes y nivel se usan solo en TallerQuimica;
-- kit y modalidad se usan solo en TallerRobotica.
CREATE TABLE reserva_taller (
    codigo              VARCHAR(8)    NOT NULL,
    id_tipo             INT           NOT NULL,
    descripcion         VARCHAR(150)  NOT NULL,
    sesiones            INT           NOT NULL,
    estado              VARCHAR(20)   NOT NULL DEFAULT 'Pendiente',
    codigo_institucion  VARCHAR(8)    NOT NULL,
    participantes       INT           NULL,
    nivel               VARCHAR(20)   NULL,
    kit                 VARCHAR(20)   NULL,
    modalidad           VARCHAR(20)   NULL,
    CONSTRAINT pk_reserva_taller PRIMARY KEY (codigo),
    CONSTRAINT fk_reserva_tipo FOREIGN KEY (id_tipo) REFERENCES tipo_taller (id_tipo),
    CONSTRAINT fk_reserva_institucion FOREIGN KEY (codigo_institucion) REFERENCES institucion (codigo),
    CONSTRAINT ck_reserva_codigo CHECK (codigo REGEXP '^LAB-[0-9]{4}$'),
    CONSTRAINT ck_reserva_sesiones CHECK (sesiones BETWEEN 1 AND 100),
    CONSTRAINT ck_reserva_estado CHECK (estado IN ('Pendiente', 'En proceso', 'Finalizada')),
    CONSTRAINT ck_reserva_subtipo CHECK (
        (id_tipo = 1 AND participantes BETWEEN 1 AND 500 AND nivel IN ('Inicial', 'Avanzado')
            AND kit IS NULL AND modalidad IS NULL)
        OR
        (id_tipo = 2 AND kit IN ('Básico', 'Completo') AND modalidad IN ('Guiada', 'Autónoma')
            AND participantes IS NULL AND nivel IS NULL)
    )
);

-- Datos iniciales
INSERT INTO tipo_taller (id_tipo, descripcion) VALUES (1, 'TallerQuimica');
INSERT INTO tipo_taller (id_tipo, descripcion) VALUES (2, 'TallerRobotica');

-- Datos ficticios de prueba
INSERT INTO institucion (codigo, nombre, correo) VALUES
    ('ENT-0001', 'Colegio Cumbre Austral', 'contacto@cumbreaustral.cl'),
    ('ENT-0002', 'Liceo Horizonte Verde', 'info@horizonteverde.cl'),
    ('ENT-0003', 'Escuela Rayuela Digital', 'secretaria@rayueladigital.cl');

INSERT INTO reserva_taller (codigo, id_tipo, descripcion, sesiones, estado, codigo_institucion,
                            participantes, nivel, kit, modalidad) VALUES
    ('LAB-0001', 1, 'Reacciones químicas con indicadores', 2, 'Pendiente', 'ENT-0001', 10, 'Avanzado', NULL, NULL),
    ('LAB-0002', 2, 'Robots seguidores de línea', 3, 'En proceso', 'ENT-0002', NULL, NULL, 'Completo', 'Autónoma'),
    ('LAB-0003', 1, 'Laboratorio de cristales', 4, 'Finalizada', 'ENT-0003', 25, 'Inicial', NULL, NULL),
    ('LAB-0004', 2, 'Introducción a sensores', 2, 'Pendiente', 'ENT-0001', NULL, NULL, 'Básico', 'Guiada');

-- Consultas de verificacion para pruebas
-- SELECT * FROM reserva_taller WHERE estado != 'Finalizada';
-- SELECT codigo, nombre, correo FROM institucion;
