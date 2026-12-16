CREATE TABLE IF NOT EXISTS aulas (
                                     id BIGINT NOT NULL AUTO_INCREMENT,
                                     nombre VARCHAR(255) NOT NULL UNIQUE,
    capacidad INT NOT NULL,
    ubicacion VARCHAR(255) NOT NULL,
    recursos VARCHAR(255) NOT NULL,
    disponible BOOLEAN NOT NULL DEFAULT TRUE,
    PRIMARY KEY (id)
    );

CREATE TABLE IF NOT EXISTS profesores (
                                          id BIGINT NOT NULL AUTO_INCREMENT,
                                          nombre VARCHAR(50) NOT NULL,
    apellidos VARCHAR(100) NOT NULL,
    email VARCHAR(255) NOT NULL UNIQUE,
    telefono VARCHAR(255) NOT NULL,
    especialidad VARCHAR(255) NOT NULL,
    fotografia VARCHAR(255),
    activo BOOLEAN NOT NULL DEFAULT TRUE,
    PRIMARY KEY (id)
    );

CREATE TABLE IF NOT EXISTS cursos (
                                      id BIGINT NOT NULL AUTO_INCREMENT,
                                      nombre VARCHAR(255) NOT NULL UNIQUE,
    descripcion VARCHAR(500) NOT NULL,
    duracion INT NOT NULL,
    precio DECIMAL(10,2) NOT NULL,
    fecha_inicio DATE NOT NULL,
    fecha_fin DATE NOT NULL,
    activo BOOLEAN NOT NULL DEFAULT TRUE,
    aula_id BIGINT NOT NULL,
    PRIMARY KEY (id),
    CONSTRAINT fk_cursos_aulas
    FOREIGN KEY (aula_id) REFERENCES aulas(id)
    );

CREATE TABLE IF NOT EXISTS profesores_cursos (
                                                 profesor_id BIGINT NOT NULL,
                                                 curso_id BIGINT NOT NULL,
                                                 PRIMARY KEY (profesor_id, curso_id),
    CONSTRAINT fk_pc_profesor
    FOREIGN KEY (profesor_id) REFERENCES profesores(id),
    CONSTRAINT fk_pc_curso
    FOREIGN KEY (curso_id) REFERENCES cursos(id)
    );

CREATE TABLE IF NOT EXISTS alumno (
                                      id BIGINT NOT NULL AUTO_INCREMENT,
                                      dni VARCHAR(9) NOT NULL UNIQUE,
    nombre VARCHAR(60) NOT NULL,
    apellidos VARCHAR(100) NOT NULL,
    email VARCHAR(120) NOT NULL UNIQUE,
    telefono VARCHAR(9) NOT NULL,
    fecha_nacimiento DATE NOT NULL,
    activo BOOLEAN NOT NULL DEFAULT TRUE,
    PRIMARY KEY (id)
    );

CREATE TABLE IF NOT EXISTS matricula (
                                         id BIGINT NOT NULL AUTO_INCREMENT,
                                         codigo VARCHAR(9) NOT NULL UNIQUE,
    alumno_id BIGINT NOT NULL,
    curso_id BIGINT NOT NULL,
    fecha_matricula DATE NOT NULL,
    estado VARCHAR(20) NOT NULL,
    PRIMARY KEY (id),
    CONSTRAINT uk_matricula_alumno_curso UNIQUE (alumno_id, curso_id),
    CONSTRAINT fk_matricula_alumno FOREIGN KEY (alumno_id) REFERENCES alumno(id),
    CONSTRAINT fk_matricula_curso FOREIGN KEY (curso_id) REFERENCES cursos(id)
    );

CREATE TABLE IF NOT EXISTS pago (
                                    id BIGINT NOT NULL AUTO_INCREMENT,
                                    referencia VARCHAR(10) NOT NULL UNIQUE,
    fecha DATE NOT NULL,
    importe DECIMAL(10,2) NOT NULL,
    metodo VARCHAR(20) NOT NULL,
    estado VARCHAR(20) NOT NULL,
    matricula_id BIGINT NOT NULL,
    PRIMARY KEY (id),
    CONSTRAINT fk_pago_matricula FOREIGN KEY (matricula_id) REFERENCES matricula(id)
    );

CREATE TABLE IF NOT EXISTS examenes (
                                        id BIGINT NOT NULL AUTO_INCREMENT,
                                        titulo VARCHAR(120) NOT NULL,
    fecha DATE NOT NULL,
    nota_maxima DECIMAL(4,2) NOT NULL,
    porcentaje INT NOT NULL,
    curso_id BIGINT NOT NULL,
    PRIMARY KEY (id),
    CONSTRAINT fk_examen_curso FOREIGN KEY (curso_id) REFERENCES cursos(id)
    );

CREATE TABLE IF NOT EXISTS evaluaciones (
                                            id BIGINT NOT NULL AUTO_INCREMENT,
                                            fecha DATE NOT NULL,
                                            nota DECIMAL(4,2) NOT NULL,
    observaciones VARCHAR(500),
    alumno_id BIGINT NOT NULL,
    examen_id BIGINT NOT NULL,
    PRIMARY KEY (id),
    CONSTRAINT uk_evaluacion_alumno_examen UNIQUE (alumno_id, examen_id),
    CONSTRAINT fk_evaluacion_alumno FOREIGN KEY (alumno_id) REFERENCES alumno(id),
    CONSTRAINT fk_evaluacion_examen FOREIGN KEY (examen_id) REFERENCES examenes(id)
    );

CREATE TABLE IF NOT EXISTS certificados (
                                            id BIGINT NOT NULL AUTO_INCREMENT,
                                            codigo VARCHAR(9) NOT NULL UNIQUE,
    fecha_emision DATE NOT NULL,
    tipo VARCHAR(20) NOT NULL,
    matricula_id BIGINT NOT NULL UNIQUE,
    PRIMARY KEY (id),
    CONSTRAINT fk_certificado_matricula FOREIGN KEY (matricula_id) REFERENCES matricula(id)
    );

CREATE TABLE IF NOT EXISTS recibos (
                                       id BIGINT NOT NULL AUTO_INCREMENT,
                                       numero VARCHAR(10) NOT NULL UNIQUE,
    fecha_emision DATE NOT NULL,
    importe DECIMAL(10,2) NOT NULL,
    concepto VARCHAR(200) NOT NULL,
    pago_id BIGINT NOT NULL UNIQUE,
    PRIMARY KEY (id),
    CONSTRAINT fk_recibo_pago FOREIGN KEY (pago_id) REFERENCES pago(id)
    );

CREATE TABLE IF NOT EXISTS users (
                                     id BIGINT NOT NULL AUTO_INCREMENT,
                                     email VARCHAR(120) NOT NULL UNIQUE,
    password VARCHAR(100) NULL,
    enabled BOOLEAN NOT NULL DEFAULT TRUE,
    first_name VARCHAR(50) NOT NULL,
    last_name VARCHAR(50) NOT NULL,
    created_date TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    last_modified_date TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    last_password_change_date TIMESTAMP NULL,
    PRIMARY KEY (id)
    );

CREATE TABLE IF NOT EXISTS user_identities (
    id BIGINT NOT NULL AUTO_INCREMENT,
    provider VARCHAR(30) NOT NULL,
    provider_user_id VARCHAR(255) NOT NULL,
    provider_username VARCHAR(255),
    email VARCHAR(255),
    avatar_url VARCHAR(1000),
    linked_at DATETIME(6),
    last_login_at DATETIME(6),
    user_id BIGINT NOT NULL,
    PRIMARY KEY (id),
    UNIQUE (provider, provider_user_id),
    FOREIGN KEY (user_id) REFERENCES users(id)
);

CREATE TABLE IF NOT EXISTS roles (
                                     id BIGINT NOT NULL AUTO_INCREMENT,
                                     name VARCHAR(50) NOT NULL UNIQUE,
    PRIMARY KEY (id)
    );

CREATE TABLE IF NOT EXISTS user_roles (
                                          user_id BIGINT NOT NULL,
                                          role_id BIGINT NOT NULL,
                                          PRIMARY KEY (user_id, role_id),
    CONSTRAINT fk_user_roles_user FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE,
    CONSTRAINT fk_user_roles_role FOREIGN KEY (role_id) REFERENCES roles(id) ON DELETE CASCADE
    );

-- Cuentas externas (Twitch, Facebook...) vinculadas a un usuario local.
-- La misma cuenta externa (provider + provider_user_id) no puede pertenecer a dos usuarios.
CREATE TABLE IF NOT EXISTS user_identities (
                                               id BIGINT NOT NULL AUTO_INCREMENT,
                                               provider VARCHAR(30) NOT NULL,
    provider_user_id VARCHAR(255) NOT NULL,
    provider_username VARCHAR(255) NULL,
    email VARCHAR(255) NULL,
    avatar_url VARCHAR(1000) NULL,
    linked_at DATETIME(6) NULL,
    last_login_at DATETIME(6) NULL,
    user_id BIGINT NOT NULL,
    PRIMARY KEY (id),
    CONSTRAINT uk_identity_provider_user UNIQUE (provider, provider_user_id),
    CONSTRAINT fk_identity_user FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE
    );

-- Si la tabla users ya existia con password NOT NULL (volumen de Docker antiguo), la relaja.
-- Es idempotente: se puede ejecutar en cada arranque sin problema.
ALTER TABLE users MODIFY password VARCHAR(100) NULL;