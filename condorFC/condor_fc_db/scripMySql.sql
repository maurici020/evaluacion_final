DROP DATABASE IF EXISTS condor_fc_db;

CREATE DATABASE condor_fc_db;

USE condor_fc_db;

CREATE TABLE director_tecnico(
    rut VARCHAR(12) PRIMARY KEY,
    nombre_completo VARCHAR(100) NOT NULL,
    licencia VARCHAR(20) NOT NULL,
    telefono VARCHAR(9) NOT NULL
);

CREATE TABLE futbolista(
    codigo_ficha VARCHAR(8) PRIMARY KEY,
    nombre_completo VARCHAR(100) NOT NULL,
    edad INT NOT NULL,
    dorsal INT NOT NULL,
    estado VARCHAR(20) NOT NULL,
    fecha_ingreso DATE NOT NULL,
    tipo_jugador VARCHAR(20) NOT NULL,
    rut_dt VARCHAR(12) NOT NULL,
    sueldo_base INT NULL,
    goles_asistencias INT NULL,
    categoria_formativa VARCHAR(20) NULL,
    porcentaje_asistencia INT NULL,
    FOREIGN KEY (rut_dt) REFERENCES director_tecnico(rut)
);

INSERT INTO director_tecnico VALUES('15432890-1', 'Carlos Caszely', 'Licencia PRO', '987654321');
INSERT INTO director_tecnico VALUES('18234567-K', 'Marcelo Bielsa', 'Licencia A', '912345678');

INSERT INTO futbolista VALUES('JUG-0001', 'Arturo Vidal', 36, 23, 'Disponible', '2026-01-15', 'PROFESIONAL', '15432890-1', 5000000, 5, null, null);
INSERT INTO futbolista VALUES('JUG-0002', 'Alexis Sánchez', 35, 7, 'Disponible', '2026-02-01', 'PROFESIONAL', '15432890-1', 6000000, 8, null, null);
INSERT INTO futbolista VALUES('JUG-0003', 'Damián Pizarro', 19, 9, 'En evaluación', '2026-03-10', 'JUVENIL', '15432890-1', null, null, 'Proyección', 95);
INSERT INTO futbolista VALUES('JUG-0004', 'Lucas Assadi', 20, 10, 'Disponible', '2026-03-12', 'PROFESIONAL', '18234567-K', 2500000, 3, null, null);