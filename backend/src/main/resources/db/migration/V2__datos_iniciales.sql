-- =====================================================================
-- V2: datos iniciales obligatorios (roles fijos y administrador inicial)
-- =====================================================================

INSERT INTO rol (nombre, descripcion) VALUES
    ('ADMINISTRADOR',     'Gestiona usuarios y roles; puede realizar todas las operaciones del sistema.'),
    ('GESTOR_INVENTARIO', 'Gestiona libros, bloques y ejemplares.'),
    ('GESTOR_MEMBRESIAS', 'Gestiona lectores, planes, suscripciones, pagos y préstamos.');

-- Administrador inicial. Usuario: admin / Contraseña: admin123 (hash BCrypt)
INSERT INTO usuario (nombre_usuario, contrasena, nombre, apellido, email) VALUES
    ('admin', '$2y$10$SDJRkSDhPXr35yoyquF3te4hDyXVEj0y2tx4H2p2gHMTZpls8.ZZm',
     'Administrador', 'del Sistema', 'admin@biblioteca.local');

INSERT INTO usuario_rol (id_usuario, id_rol)
SELECT u.id_usuario, r.id_rol FROM usuario u, rol r
WHERE u.nombre_usuario = 'admin' AND r.nombre = 'ADMINISTRADOR';
