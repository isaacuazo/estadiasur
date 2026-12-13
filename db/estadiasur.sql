CREATE DATABASE IF NOT EXISTS estadiasur
  CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE estadiasur;

CREATE TABLE anfitrion (
                           rut      VARCHAR(10)  PRIMARY KEY,
                           nombre   VARCHAR(100) NOT NULL,
                           telefono CHAR(9)      NOT NULL
);

CREATE TABLE alojamiento (
                             codigo        VARCHAR(8)   PRIMARY KEY,
                             tipo          ENUM('CABANA','DEPARTAMENTO') NOT NULL,
                             titulo        VARCHAR(100) NOT NULL,
                             noches        INT          NOT NULL,
                             tarifa_base   INT          NOT NULL,
                             estado        ENUM('DISPONIBLE','RESERVADO','EN_ESTADIA','FINALIZADO')
                  NOT NULL DEFAULT 'DISPONIBLE',
                             rut_anfitrion VARCHAR(10)  NOT NULL,
                             CONSTRAINT chk_noches  CHECK (noches BETWEEN 1 AND 60),
                             CONSTRAINT chk_tarifa  CHECK (tarifa_base > 0),
                             CONSTRAINT fk_aloj_anf FOREIGN KEY (rut_anfitrion)
                                 REFERENCES anfitrion(rut)
);

CREATE TABLE cabana (
                        codigo          VARCHAR(8) PRIMARY KEY,
                        capacidad       INT        NOT NULL,
                        terraza_quincho BOOLEAN    NOT NULL,
                        CONSTRAINT chk_capacidad CHECK (capacidad BETWEEN 1 AND 12),
                        CONSTRAINT fk_cabana_aloj FOREIGN KEY (codigo)
                            REFERENCES alojamiento(codigo) ON DELETE CASCADE
);

CREATE TABLE departamento (
                              codigo          VARCHAR(8) PRIMARY KEY,
                              piso            INT        NOT NULL,
                              estacionamiento BOOLEAN    NOT NULL,
                              CONSTRAINT chk_piso CHECK (piso BETWEEN 1 AND 40),
                              CONSTRAINT fk_depto_aloj FOREIGN KEY (codigo)
                                  REFERENCES alojamiento(codigo) ON DELETE CASCADE
);