-- Usuarios
INSERT INTO usuarios (email, password, nombre, rol) VALUES
('admin@test.com', 'admin123', 'Administrador', 'ADMIN'),
('user@test.com', 'user123', 'Usuario Normal', 'USER'),
('cliente@test.com', 'cliente123', 'Cliente Premium', 'CLIENT');

-- Productos
INSERT INTO productos (nombre, precio, descripcion, stock) VALUES
('Laptop HP', 1500.00, 'Laptop 16GB RAM, 512GB SSD', 5),
('Mouse Logitech', 25.99, 'Mouse inalámbrico', 20),
('Teclado Mecánico', 89.99, 'Teclado mecánico RGB', 15),
('Monitor 24"', 199.99, 'Monitor Full HD', 8);

-- Arriendos
INSERT INTO arriendos (nombre, precio_por_dia, descripcion, disponible) VALUES
('Proyector Epson', 50.00, 'Proyector 1080p para eventos', true),
('Sonido DJ', 120.00, 'Equipo de sonido profesional', true),
('Mesa Conferencia', 30.00, 'Mesa para 10 personas', false),
('Sillas Plegables', 2.50, 'Sillas plegables x10 unidades', true);

-- Servicios
INSERT INTO servicios (nombre, precio, descripcion, duracion) VALUES
('Instalación Equipos', 100.00, 'Instalación profesional', '2 horas'),
('Mantenimiento', 75.00, 'Mantenimiento preventivo', '1 hora'),
('Capacitación', 150.00, 'Capacitación uso equipos', '3 horas'),
('Soporte Técnico', 50.00, 'Soporte 24/7', '1 hora');

-- Pedidos
INSERT INTO pedidos (usuario_email, total, fecha) VALUES
('user@test.com', 175.00, '2024-01-15 10:30:00'),
('cliente@test.com', 320.50, '2024-01-16 14:45:00');