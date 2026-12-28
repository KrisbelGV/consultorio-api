INSERT INTO especialidad (id, nombre, descripcion)
SELECT 1, 'Dermatología', 'Diagnóstico y tratamiento de afecciones de la piel, cabello y uñas.'
WHERE NOT EXISTS (SELECT 1 FROM especialidad WHERE id = 1);

INSERT INTO especialidad (id, nombre, descripcion)
SELECT 2, 'Nutrición', 'Evaluación y planificación dietética personalizada.'
WHERE NOT EXISTS (SELECT 1 FROM especialidad WHERE id = 2);

INSERT INTO especialidad (id, nombre, descripcion)
SELECT 3, 'Pediatría', 'Atención médica integral para niños y adolescentes.'
WHERE NOT EXISTS (SELECT 1 FROM especialidad WHERE id = 3);

INSERT INTO especialidad (id, nombre, descripcion)
SELECT 4, 'Cardiología', 'Diagnóstico y tratamiento de enfermedades del corazón.'
WHERE NOT EXISTS (SELECT 1 FROM especialidad WHERE id = 4);

INSERT INTO especialidad (id, nombre, descripcion)
SELECT 5, 'Traumatología', 'Diagnóstico y tratamiento de lesiones del sistema musculoesquelético.'
WHERE NOT EXISTS (SELECT 1 FROM especialidad WHERE id = 5);

INSERT INTO doctor (id, nombre, correo, telefono, matricula, fecha_ingreso, activo)
SELECT 1, 'Valentina Ríos', 'valentina.rios@example.com', '+58 412 1234567', 'MPPS-12345', '2024-01-15', true
WHERE NOT EXISTS (SELECT 1 FROM doctor WHERE id = 1);

INSERT INTO doctor (id, nombre, correo, telefono, matricula, fecha_ingreso, activo)
SELECT 2, 'Carlos Pérez', 'carlos.perez@example.com', '+58 414 7654321', 'MPPS-67890', '2024-06-20', true
WHERE NOT EXISTS (SELECT 1 FROM doctor WHERE id = 2);

INSERT INTO doctor (id, nombre, correo, telefono, matricula, fecha_ingreso, activo)
SELECT 3, 'Ana Gómez', 'ana.gomez@example.com', '+58 416 1112222', 'MPPS-11111', '2025-03-10', true
WHERE NOT EXISTS (SELECT 1 FROM doctor WHERE id = 3);

INSERT INTO doctor (id, nombre, correo, telefono, matricula, fecha_ingreso, activo)
SELECT 4, 'Luis Martínez', 'luis.martinez@example.com', '+58 412 3334444', 'MPPS-22222', '2023-11-01', true
WHERE NOT EXISTS (SELECT 1 FROM doctor WHERE id = 4);

INSERT INTO doctor (id, nombre, correo, telefono, matricula, fecha_ingreso, activo)
SELECT 5, 'Sofía Torres', 'sofia.torres@example.com', '+58 414 5556666', 'MPPS-33333', '2025-09-05', false
WHERE NOT EXISTS (SELECT 1 FROM doctor WHERE id = 5);

INSERT INTO doctor_especialidad (id, doctor_id, especialidad_id)
SELECT 1, 1, 1 WHERE NOT EXISTS (SELECT 1 FROM doctor_especialidad WHERE id = 1);

INSERT INTO doctor_especialidad (id, doctor_id, especialidad_id)
SELECT 2, 1, 2 WHERE NOT EXISTS (SELECT 1 FROM doctor_especialidad WHERE id = 2);

INSERT INTO doctor_especialidad (id, doctor_id, especialidad_id)
SELECT 3, 2, 1 WHERE NOT EXISTS (SELECT 1 FROM doctor_especialidad WHERE id = 3);

INSERT INTO doctor_especialidad (id, doctor_id, especialidad_id)
SELECT 4, 2, 3 WHERE NOT EXISTS (SELECT 1 FROM doctor_especialidad WHERE id = 4);

INSERT INTO doctor_especialidad (id, doctor_id, especialidad_id)
SELECT 5, 3, 4 WHERE NOT EXISTS (SELECT 1 FROM doctor_especialidad WHERE id = 5);

INSERT INTO doctor_especialidad (id, doctor_id, especialidad_id)
SELECT 6, 3, 5 WHERE NOT EXISTS (SELECT 1 FROM doctor_especialidad WHERE id = 6);

INSERT INTO doctor_especialidad (id, doctor_id, especialidad_id)
SELECT 7, 4, 5 WHERE NOT EXISTS (SELECT 1 FROM doctor_especialidad WHERE id = 7);

INSERT INTO horario (id, doctor_id, dia_semana, hora_inicio, hora_fin)
SELECT 1, 1, 'LUNES', '07:00:00', '11:00:00' WHERE NOT EXISTS (SELECT 1 FROM horario WHERE id = 1);

INSERT INTO horario (id, doctor_id, dia_semana, hora_inicio, hora_fin)
SELECT 2, 1, 'MIERCOLES', '11:00:00', '15:00:00' WHERE NOT EXISTS (SELECT 1 FROM horario WHERE id = 2);

INSERT INTO horario (id, doctor_id, dia_semana, hora_inicio, hora_fin)
SELECT 3, 2, 'MARTES', '08:30:00', '12:30:00' WHERE NOT EXISTS (SELECT 1 FROM horario WHERE id = 3);

INSERT INTO horario (id, doctor_id, dia_semana, hora_inicio, hora_fin)
SELECT 4, 2, 'JUEVES', '12:00:00', '15:00:00' WHERE NOT EXISTS (SELECT 1 FROM horario WHERE id = 4);

INSERT INTO horario (id, doctor_id, dia_semana, hora_inicio, hora_fin)
SELECT 5, 3, 'LUNES', '10:30:00', '14:30:00' WHERE NOT EXISTS (SELECT 1 FROM horario WHERE id = 5);

INSERT INTO horario (id, doctor_id, dia_semana, hora_inicio, hora_fin)
SELECT 6, 3, 'VIERNES', '07:30:00', '11:30:00' WHERE NOT EXISTS (SELECT 1 FROM horario WHERE id = 6);

INSERT INTO horario (id, doctor_id, dia_semana, hora_inicio, hora_fin)
SELECT 7, 4, 'MARTES', '13:00:00', '15:00:00' WHERE NOT EXISTS (SELECT 1 FROM horario WHERE id = 7);

INSERT INTO horario (id, doctor_id, dia_semana, hora_inicio, hora_fin)
SELECT 8, 4, 'SABADO', '09:00:00', '13:00:00' WHERE NOT EXISTS (SELECT 1 FROM horario WHERE id = 8);

INSERT INTO usuario (nombre, correo, telefono, ci, password, rol)
SELECT 'admin', 'admin@example.com', '0000000000', 'V-00000000',
       '$2a$10$wv4r5jpQ53YS3MdT/ptPb.Zd24nqDunx5pOARNYlQ5UILMcJkpX7i', 'ROLE_ADMIN'
WHERE NOT EXISTS (SELECT 1 FROM usuario WHERE correo = 'admin@example.com');

INSERT INTO usuario (nombre, correo, telefono, ci, password, rol)
SELECT 'user', 'user@example.com', '+58 414 7654321', 'V-00000001',
       '$2a$10$hEFyuIZP2VDsZjsPmyZnguAfU3A.VJREropz1297yCpy/Z92BlZOa', 'ROLE_USER'
WHERE NOT EXISTS (SELECT 1 FROM usuario WHERE correo = 'user@example.com');

INSERT INTO usuario (nombre, correo, telefono, ci, password, rol)
SELECT 'María López', 'maria@example.com', '+58 412 9998888', 'V-12345678',
       '$2a$10$ywp0v9okz.vZvE7P1G0IjOAWswHktp9R88GscyEXkXyU7C1gYb5.i', 'ROLE_USER'
WHERE NOT EXISTS (SELECT 1 FROM usuario WHERE correo = 'maria@example.com');

INSERT INTO cita (id, usuario_id, doctor_id, especialidad_id, fecha_hora, motivo, estado)
SELECT 1, 2, 1, 2, '2027-01-04 09:00:00', 'Revisión nutricional', 'PROGRAMADA'
WHERE NOT EXISTS (SELECT 1 FROM cita WHERE id = 1);

INSERT INTO cita (id, usuario_id, doctor_id, especialidad_id, fecha_hora, motivo, estado)
SELECT 2, 2, 2, 1, '2027-01-05 10:00:00', 'Consulta dermatológica', 'CANCELADA'
WHERE NOT EXISTS (SELECT 1 FROM cita WHERE id = 2);

INSERT INTO cita (id, usuario_id, doctor_id, especialidad_id, fecha_hora, motivo, estado)
SELECT 3, 3, 3, 4, '2027-01-04 14:00:00', 'Chequeo cardiológico', 'PROGRAMADA'
WHERE NOT EXISTS (SELECT 1 FROM cita WHERE id = 3);