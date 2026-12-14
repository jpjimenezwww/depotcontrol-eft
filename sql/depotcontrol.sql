
-- base con datos de ejemplo.
--   propietario: dueños de contenedores, navieras o clientes (clase Propietario).
--   cliente: RUT y teléfono de los propietarios que son clientes (clase Cliente).
--   contenedor: datos comunes de todos los contenedores (clase Contenedor).
--   contenedor_reefer : temperatura de los contenedores refrigerados (clase ContenedorReefer).
-- NO se guardan los días en patio ni el costo: el programa los calcula con la
-- fecha de ingreso y la fecha de hoy (el costo usa polimorfismo).

SET NAMES utf8mb4;

DROP DATABASE IF EXISTS depotcontrol;

CREATE DATABASE depotcontrol
    CHARACTER SET utf8mb4
    COLLATE utf8mb4_unicode_ci;

USE depotcontrol;

-- Dueños de contenedores: un propietario puede tener muchos contenedores
CREATE TABLE propietario (
                             id_propietario  INT          NOT NULL AUTO_INCREMENT,
                             tipo            VARCHAR(10)  NOT NULL,
                             nombre          VARCHAR(80)  NOT NULL,
                             PRIMARY KEY (id_propietario),
                             CONSTRAINT ck_propietario_tipo CHECK (tipo IN ('NAVIERA', 'CLIENTE'))
) ENGINE = InnoDB;

-- Datos que solo tienen los clientes; se borran junto con su propietario
CREATE TABLE cliente (
                         id_propietario  INT          NOT NULL,
                         rut             VARCHAR(12)  NOT NULL,
                         telefono        VARCHAR(15)  NULL,
                         PRIMARY KEY (id_propietario),
                         CONSTRAINT uq_cliente_rut UNIQUE (rut),
                         CONSTRAINT fk_cliente_propietario
                             FOREIGN KEY (id_propietario) REFERENCES propietario (id_propietario)
                                 ON DELETE CASCADE
) ENGINE = InnoDB;

-- Datos que tienen todos los contenedores
CREATE TABLE contenedor (
                            id_contenedor   INT          NOT NULL AUTO_INCREMENT,
                            tipo            VARCHAR(10)  NOT NULL,
                            id_propietario  INT          NOT NULL,
                            codigo          CHAR(11)     NOT NULL,
                            tamano_pies     SMALLINT     NOT NULL,
                            fecha_ingreso   DATE         NOT NULL,
                            PRIMARY KEY (id_contenedor),
                            CONSTRAINT uq_contenedor_codigo UNIQUE (codigo),
                            CONSTRAINT fk_contenedor_propietario
                                FOREIGN KEY (id_propietario) REFERENCES propietario (id_propietario),
                            CONSTRAINT ck_contenedor_tipo CHECK (tipo IN ('DRY', 'REEFER')),
                            CONSTRAINT ck_contenedor_tamano CHECK (tamano_pies IN (20, 40))
) ENGINE = InnoDB;

-- Temperatura de los reefer; se borra junto con su contenedor
CREATE TABLE contenedor_reefer (
                                   id_contenedor  INT           NOT NULL,
                                   temperatura    DECIMAL(4,1)  NOT NULL,
                                   PRIMARY KEY (id_contenedor),
                                   CONSTRAINT fk_contenedor_reefer_contenedor
                                       FOREIGN KEY (id_contenedor) REFERENCES contenedor (id_contenedor)
                                           ON DELETE CASCADE,
                                   CONSTRAINT ck_contenedor_reefer_temperatura CHECK (temperatura BETWEEN -30 AND 30)
) ENGINE = InnoDB;

-- ---------------------------------------------------------------------
-- Datos iniciales
-- ---------------------------------------------------------------------

-- Las 6 navieras con las que trabaja el depósito
INSERT INTO propietario (id_propietario, tipo, nombre) VALUES
                                                           (1, 'NAVIERA', 'CMA CGM'),
                                                           (2, 'NAVIERA', 'COSCO'),
                                                           (3, 'NAVIERA', 'HAPAG-LLOYD'),
                                                           (4, 'NAVIERA', 'MAERSK'),
                                                           (5, 'NAVIERA', 'MSC'),
                                                           (6, 'NAVIERA', 'OOCL');

-- Dos clientes de ejemplo (más se registran desde la aplicación)
INSERT INTO propietario (id_propietario, tipo, nombre) VALUES
                                                           (7, 'CLIENTE', 'Frutícola del Valle Ltda'),
                                                           (8, 'CLIENTE', 'Juan Pérez');

INSERT INTO cliente (id_propietario, rut, telefono) VALUES
                                                        (7, '76.123.456-0', '226543210'),
                                                        (8, '12.345.678-5', NULL);

-- Las fechas son relativas a hoy para que los días en patio siempre se vean
-- igual al cargar el script (CURDATE() = hoy cuenta como día 1)
INSERT INTO contenedor (id_contenedor, tipo, id_propietario, codigo, tamano_pies, fecha_ingreso) VALUES
                                                                                                     (1, 'DRY',    5, 'MSCU1234567', 40, CURDATE() - INTERVAL 4 DAY),
                                                                                                     (2, 'REEFER', 6, 'OOLU7654321', 40, CURDATE() - INTERVAL 2 DAY),
                                                                                                     (3, 'DRY',    4, 'MAEU1112223', 20, CURDATE() - INTERVAL 9 DAY),
                                                                                                     (4, 'REEFER', 3, 'HLXU4445556', 20, CURDATE() - INTERVAL 1 DAY),
                                                                                                     (5, 'DRY',    1, 'CMAU9998887', 20, CURDATE()),
                                                                                                     (6, 'DRY',    2, 'CSNU5554443', 40, CURDATE() - INTERVAL 6 DAY),
                                                                                                     (7, 'REEFER', 7, 'FRVU2223334', 40, CURDATE() - INTERVAL 3 DAY);

INSERT INTO contenedor_reefer (id_contenedor, temperatura) VALUES
                                                               (2, -18.0),
                                                               (4, 4.5),
                                                               (7, 2.0);

-- ---------------------------------------------------------------------
-- Consulta de verificación: días y costo calculados como lo hace el programa
-- (tarifa 20' = $5.000, 40' = $8.000; energía reefer = $12.000 por día)
-- ---------------------------------------------------------------------
SELECT c.codigo,
       c.tipo,
       c.tamano_pies,
       p.nombre AS propietario,
       p.tipo AS tipo_propietario,
       c.fecha_ingreso,
       DATEDIFF(CURDATE(), c.fecha_ingreso) + 1 AS dias_en_patio,
       r.temperatura,
       (DATEDIFF(CURDATE(), c.fecha_ingreso) + 1)
           * (IF(c.tamano_pies = 20, 5000, 8000) + IF(c.tipo = 'REEFER', 12000, 0)) AS costo_almacenaje
FROM contenedor c
         JOIN propietario p ON p.id_propietario = c.id_propietario
         LEFT JOIN contenedor_reefer r ON r.id_contenedor = c.id_contenedor
ORDER BY c.codigo;
