-- Datos de ejemplo basados en el capítulo 3 del informe (solo entorno académico).
INSERT INTO taller (razon_social, ruc, direccion, telefono)
VALUES ('Confecciones San Antonio', '20601234567', 'Jr. Antonio Bazo 845, La Victoria, Lima', '014567890');
INSERT INTO cargo (nombre_cargo)
VALUES ('Costurero'),
       ('Remallador'),
       ('Recubridor');
INSERT INTO prenda (nombre_prenda)
VALUES ('Polo básico'),
       ('Polo cuello camisero'),
       ('Polera'),
       ('Buzo deportivo');
INSERT INTO operacion (nombre_operacion)
VALUES ('Costura recta'),
       ('Remalle'),
       ('Recubierto');
INSERT INTO tarifa (id_prenda, id_operacion, precio_unitario)
VALUES (1, 2, 1.50),
       (1, 1, 1.20),
       (1, 3, 1.00),
       (2, 2, 2.00),
       (2, 1, 2.50),
       (3, 1, 2.50),
       (4, 3, 2.00);
INSERT INTO trabajador (id_taller, id_cargo, nombres, apellidos, dni, telefono, fecha_ingreso)
VALUES (1, 2, 'Carlos Alberto', 'Gómez Ruiz', '72145896', '987654321', '2022-03-15');
