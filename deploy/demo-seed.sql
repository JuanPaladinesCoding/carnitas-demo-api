-- Datos base de la demo (ejecutar una vez en Neon, despues del primer arranque del backend)
INSERT INTO roles (nombre) VALUES ('ROLE_ADMIN'),('ROLE_CUSTOMER'),('ROLE_REPARTIDOR') ON CONFLICT DO NOTHING;

INSERT INTO usuarios (id, nombre, apellido, correo_electronico, contrasena_hash, fecha_creacion, saldo_cashback, version, activo)
VALUES (gen_random_uuid(), 'Admin', 'Demo', 'admin@demo.ec', '$2a$10$b7zkzcNzDtAWCPXPuP253uWNaLZupzeIrvXr7IVjBX42ay1WYZ6i2', now(), 0, 0, true)
ON CONFLICT (correo_electronico) DO NOTHING;

INSERT INTO usuario_roles (usuario_id, rol_id)
SELECT u.id, r.id FROM usuarios u, roles r WHERE u.correo_electronico='admin@demo.ec' AND r.nombre='ROLE_ADMIN'
ON CONFLICT DO NOTHING;

INSERT INTO zonas_envio (nombre_zona, costo_base, compra_minima_envio_gratis, activo)
SELECT * FROM (VALUES ('Centro',1.50,25.00,true),('Norte',2.00,30.00,true),('Sur',2.50,35.00,true)) v
WHERE NOT EXISTS (SELECT 1 FROM zonas_envio);

INSERT INTO secuencia_factura (id, ultimo_numero) VALUES (1, 0) ON CONFLICT DO NOTHING;
