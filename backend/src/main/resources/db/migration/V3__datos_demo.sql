-- =====================================================================
-- V3: datos de demostración (usuarios gestores, planes, bloques, libros y lectores)
-- Permiten probar el sistema apenas se levanta. Contraseñas en el README.
-- =====================================================================

-- inventario / inventario123   y   membresias / membresias123
INSERT INTO usuario (nombre_usuario, contrasena, nombre, apellido, email) VALUES
    ('inventario', '$2y$10$0MoqcS6K8AOW9A.sAd6HQO69jLd.75evGRxr0xqn7M9UE/0P4k.zC',
     'Ana', 'Benítez', 'inventario@biblioteca.local'),
    ('membresias', '$2y$10$koNyF4HPMkM/k7BP43xDjeKSZY./5JQJY/7/gx15xozZsWDd8CoHa',
     'Carlos', 'Duarte', 'membresias@biblioteca.local');

INSERT INTO usuario_rol (id_usuario, id_rol)
SELECT u.id_usuario, r.id_rol FROM usuario u JOIN rol r
    ON (u.nombre_usuario = 'inventario' AND r.nombre = 'GESTOR_INVENTARIO')
    OR (u.nombre_usuario = 'membresias' AND r.nombre = 'GESTOR_MEMBRESIAS');

INSERT INTO plan (nombre, precio_mensual, max_libros, dias_prestamo, multa_por_dia) VALUES
    ('Básico',  30000, 2, 7,  2000),
    ('Premium', 60000, 5, 14, 1000);

-- Bloques: el rango 300-499 queda a propósito sin bloque para mostrar ejemplares pendientes
INSERT INTO bloque (codigo, ubicacion, cdd_inicio, cdd_fin, cantidad_filas, anchura_fila, altura_fila, profundidad_fila) VALUES
    ('A1', 'Planta baja, pasillo 1, estante A', 0,   299.999, 3, 90, 30, 25),
    ('B1', 'Planta baja, pasillo 2, estante B', 500, 799.999, 3, 90, 30, 25),
    ('C1', 'Primer piso, pasillo 1, estante C', 800, 999.999, 4, 100, 32, 25);

INSERT INTO libro (isbn, titulo, autor, editorial, anio_publicacion, genero, idioma,
                   clasificacion_cdd, altura, profundidad, grosor, stock_minimo) VALUES
    ('9788437604947', 'Cien años de soledad', 'Gabriel García Márquez', 'Cátedra', 1967, 'Novela', 'Español', 863.000, 21, 14, 3.5, 2),
    ('9789871138982', 'Yo el Supremo', 'Augusto Roa Bastos', 'Losada', 1974, 'Novela', 'Español', 863.000, 22, 15, 4.0, 2),
    ('9780262033848', 'Introduction to Algorithms', 'Cormen, Leiserson, Rivest, Stein', 'MIT Press', 2009, 'Ciencia', 'Inglés', 5.100, 24, 20, 5.5, 1),
    ('9788498387087', 'Breve historia del tiempo', 'Stephen Hawking', 'Crítica', 1988, 'Ciencia', 'Español', 523.100, 20, 13, 2.0, 1),
    ('9788420412146', 'El arte de la guerra', 'Sun Tzu', 'Alianza', 2008, 'Historia', 'Español', 355.020, 18, 11, 1.5, 1);

-- Ejemplares ya ubicados (el código se genera con la secuencia, igual que hace el sistema)
INSERT INTO ejemplar (codigo, id_libro, id_bloque, fila, estado, fecha_ingreso)
SELECT 'EJ-' || LPAD(nextval('ejemplar_codigo_seq')::TEXT, 6, '0'), l.id_libro, b.id_bloque, 1, 'DISPONIBLE', CURRENT_DATE
FROM (VALUES ('9788437604947'), ('9788437604947'), ('9789871138982'),
             ('9780262033848'), ('9788498387087')) AS v(isbn)
JOIN libro l ON l.isbn = v.isbn
JOIN bloque b ON l.clasificacion_cdd BETWEEN b.cdd_inicio AND b.cdd_fin;

-- Ejemplar pendiente: su CDD (355) no tiene bloque
INSERT INTO ejemplar (codigo, id_libro, estado, motivo_sin_ubicar, fecha_ingreso)
SELECT 'EJ-' || LPAD(nextval('ejemplar_codigo_seq')::TEXT, 6, '0'), id_libro, 'PENDIENTE_UBICACION', 'SIN_BLOQUE_PARA_CDD', CURRENT_DATE
FROM libro WHERE isbn = '9788420412146';

INSERT INTO lector (numero_socio, nombre, apellido, documento, email, telefono, fecha_alta) VALUES
    ('S-' || nextval('lector_numero_socio_seq'), 'María', 'González', '4123456', 'maria@correo.com', '0981 111 222', CURRENT_DATE),
    ('S-' || nextval('lector_numero_socio_seq'), 'Juan', 'Pérez', '3987654', 'juan@correo.com', '0982 333 444', CURRENT_DATE);

-- María tiene una suscripción Premium vigente por 3 meses
INSERT INTO suscripcion (id_lector, id_plan, fecha_inicio, fecha_vencimiento, estado)
SELECT l.id_lector, p.id_plan, CURRENT_DATE, CURRENT_DATE + INTERVAL '3 months', 'ACTIVA'
FROM lector l, plan p WHERE l.documento = '4123456' AND p.nombre = 'Premium';

INSERT INTO pago (id_suscripcion, fecha_pago, meses, monto, medio_pago)
SELECT s.id_suscripcion, CURRENT_DATE, 3, 180000, 'EFECTIVO'
FROM suscripcion s JOIN lector l ON l.id_lector = s.id_lector WHERE l.documento = '4123456';
