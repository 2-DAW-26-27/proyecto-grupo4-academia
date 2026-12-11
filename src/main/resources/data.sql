
INSERT IGNORE INTO aulas (nombre, capacidad, ubicacion, recursos, disponible)
VALUES
    ('Aula 1', 25, 'Primera planta', 'Pizarra, proyector y ordenadores', TRUE),
    ('Aula 2', 20, 'Segunda planta', 'Pizarra y ordenadores', TRUE),
    ('Aula 3', 30, 'Planta baja', 'Proyector y pizarra digital', FALSE);

INSERT IGNORE INTO profesores
(nombre, apellidos, email, telefono, especialidad, fotografia, activo)
VALUES
    ('Laura', 'García López', 'laura@academia.com', '600111222', 'Programación', NULL, TRUE),
    ('Carlos', 'Martínez Ruiz', 'carlos@academia.com', '600333444', 'Bases de datos', NULL, TRUE),
    ('Ana', 'Sánchez Pérez', 'ana@academia.com', '600555666', 'Diseño web', NULL, TRUE);

INSERT IGNORE INTO cursos (nombre, descripcion, duracion, precio, fecha_inicio, fecha_fin, activo, aula_id)
SELECT 'Java básico', 'Introducción a la programación con Java', 60, 150.00, '2027-01-10', '2027-03-10', TRUE, a.id FROM aulas a WHERE a.nombre = 'Aula 1';
INSERT IGNORE INTO cursos (nombre, descripcion, duracion, precio, fecha_inicio, fecha_fin, activo, aula_id)
SELECT 'Bases de datos', 'Aprendizaje de SQL y bases de datos relacionales', 45, 120.00, '2027-02-01', '2027-03-15', TRUE, a.id FROM aulas a WHERE a.nombre = 'Aula 2';
INSERT IGNORE INTO cursos (nombre, descripcion, duracion, precio, fecha_inicio, fecha_fin, activo, aula_id)
SELECT 'Diseño web', 'Creación de páginas web con HTML y CSS', 50, 135.00, '2027-03-01', '2027-04-20', TRUE, a.id FROM aulas a WHERE a.nombre = 'Aula 1';

INSERT IGNORE INTO profesores_cursos (profesor_id, curso_id)
SELECT p.id, c.id
FROM profesores p
JOIN cursos c ON
    (p.email = 'laura@academia.com' AND c.nombre = 'Java básico') OR
    (p.email = 'carlos@academia.com' AND c.nombre = 'Bases de datos') OR
    (p.email = 'ana@academia.com' AND c.nombre = 'Diseño web');


INSERT IGNORE INTO roles (id, name) VALUES
(1, 'ROLE_ADMIN'),
(2, 'ROLE_MANAGER'),
(3, 'ROLE_USER');

-- Contraseña de todos los usuarios de prueba: password
INSERT IGNORE INTO users (id, email, password, enabled, first_name, last_name, created_date, last_modified_date, last_password_change_date) VALUES
(1, 'admin@academia.com', '$2b$12$FVRijCavVZ7Qt15.CQssHe9m/6eLAdjAv0PiOKFIjMU161wApxzye', TRUE, 'Admin', 'Academia', NOW(), NOW(), NOW()),
(2, 'manager@academia.com', '$2b$12$FVRijCavVZ7Qt15.CQssHe9m/6eLAdjAv0PiOKFIjMU161wApxzye', TRUE, 'Manager', 'Academia', NOW(), NOW(), NOW()),
(3, 'user@academia.com', '$2b$12$FVRijCavVZ7Qt15.CQssHe9m/6eLAdjAv0PiOKFIjMU161wApxzye', TRUE, 'Usuario', 'Academia', NOW(), NOW(), NOW());

INSERT IGNORE INTO user_roles (user_id, role_id) VALUES
(1, 1),
(2, 2),
(3, 3);