CREATE USER IF NOT EXISTS 'alumno_java'@'localhost' IDENTIFIED BY 'LuzEscena2026';

GRANT SELECT, INSERT, UPDATE, DELETE ON luzescena.* TO 'alumno_java'@'localhost';

FLUSH PRIVILEGES;
SHOW GRANTS FOR 'alumno_java'@'localhost';