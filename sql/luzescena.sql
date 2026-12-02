CREATE DATABASE IF NOT EXISTS luzescena
  CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE luzescena;

DROP TABLE IF EXISTS reservas_iluminacion;
DROP TABLE IF EXISTS organizadores;

CREATE TABLE organizadores (
  codigo  VARCHAR(8)   NOT NULL,
  nombre  VARCHAR(80)  NOT NULL,
  correo  VARCHAR(120) NOT NULL,
  CONSTRAINT pk_organizadores PRIMARY KEY (codigo),
  CONSTRAINT chk_org_codigo CHECK (codigo REGEXP '^ENT-[0-9]{4}$'),
  CONSTRAINT chk_org_nombre CHECK (CHAR_LENGTH(TRIM(nombre)) > 0),
  CONSTRAINT chk_org_correo CHECK (correo REGEXP '^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+[.][A-Za-z]{2,}$')
) ENGINE=InnoDB;

CREATE TABLE reservas_iluminacion (
  codigo             VARCHAR(8)   NOT NULL,
  tipo               VARCHAR(10)  NOT NULL,
  descripcion        VARCHAR(150) NOT NULL,
  cantidad_jornadas  INT          NOT NULL,
  estado             VARCHAR(12)  NOT NULL DEFAULT 'Pendiente',
  codigo_organizador VARCHAR(8)   NOT NULL,
  potencia_watts     INT          NULL,
  montaje            VARCHAR(10)  NULL,
  resolucion         VARCHAR(10)  NULL,
  soporte            VARCHAR(10)  NULL,
  CONSTRAINT pk_reservas PRIMARY KEY (codigo),
  CONSTRAINT fk_reservas_organizador FOREIGN KEY (codigo_organizador)
    REFERENCES organizadores (codigo)
    ON UPDATE RESTRICT ON DELETE RESTRICT,
  CONSTRAINT chk_res_codigo CHECK (codigo REGEXP '^LUZ-[0-9]{4}$'),
  CONSTRAINT chk_res_tipo CHECK (tipo IN ('FocoLED', 'Proyector')),
  CONSTRAINT chk_res_descripcion CHECK (CHAR_LENGTH(TRIM(descripcion)) > 0),
  CONSTRAINT chk_res_jornadas CHECK (cantidad_jornadas BETWEEN 1 AND 100),
  CONSTRAINT chk_res_estado CHECK (estado IN ('Pendiente', 'En proceso', 'Finalizada')),
  CONSTRAINT chk_res_subtipo CHECK (
    (tipo = 'FocoLED'
      AND potencia_watts BETWEEN 1 AND 500
      AND montaje IN ('Básico', 'Reforzado')
      AND resolucion IS NULL AND soporte IS NULL)
    OR
    (tipo = 'Proyector'
      AND resolucion IN ('HD', 'Full HD')
      AND soporte IN ('Mesa', 'Trípode')
      AND potencia_watts IS NULL AND montaje IS NULL)
  )
) ENGINE=InnoDB;

INSERT INTO organizadores (codigo, nombre, correo) VALUES
  ('ENT-0001', 'Productora Aurora Eventos', 'contacto@auroraeventos.cl'),
  ('ENT-0002', 'Centro Cultural Lumen',     'reservas@lumen.cl'),
  ('ENT-0003', 'Banquetería Estrella Sur',  'eventos@estrellasur.cl');

 INSERT INTO reservas_iluminacion
   (codigo, tipo, descripcion, cantidad_jornadas, estado, codigo_organizador,
    potencia_watts, montaje, resolucion, soporte) VALUES
   ('LUZ-0001', 'FocoLED',   'Iluminación escenario principal',     2, 'Pendiente',  'ENT-0001', 10,   'Reforzado', NULL,      NULL),
   ('LUZ-0002', 'Proyector', 'Proyección de fondo para concierto',  3, 'En proceso', 'ENT-0002', NULL, NULL,        'Full HD', 'Trípode'),
   ('LUZ-0003', 'FocoLED',   'Luces cálidas para cena de gala',     5, 'Finalizada', 'ENT-0001', 100,  'Básico',    NULL,      NULL),
   ('LUZ-0004', 'Proyector', 'Presentación de menú en banquete',    1, 'Pendiente',  'ENT-0003', NULL, NULL,        'HD',      'Mesa');

SELECT * FROM organizadores;

SELECT r.codigo, r.tipo, o.nombre AS organizador, r.estado,
       CASE
         WHEN r.tipo = 'FocoLED'
           THEN r.cantidad_jornadas * r.potencia_watts * IF(r.montaje = 'Reforzado', 150, 50)
         ELSE r.cantidad_jornadas * (IF(r.resolucion = 'Full HD', 3500, 2000) + IF(r.soporte = 'Trípode', 500, 0))
       END AS valor_calculado
FROM reservas_iluminacion r
JOIN organizadores o ON o.codigo = r.codigo_organizador
ORDER BY r.codigo;