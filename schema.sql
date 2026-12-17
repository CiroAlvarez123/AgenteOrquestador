-- Ejecutar en la Query Console de IntelliJ conectada a la BD ad.
CREATE TABLE IF NOT EXISTS alumno (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    nombre VARCHAR(255) NOT NULL
);

CREATE TABLE IF NOT EXISTS nota (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    asignatura VARCHAR(255) NOT NULL,
    calificacion DOUBLE NOT NULL,
    id_alumno BIGINT NOT NULL,
    FOREIGN KEY (id_alumno) REFERENCES alumno(id)
);
