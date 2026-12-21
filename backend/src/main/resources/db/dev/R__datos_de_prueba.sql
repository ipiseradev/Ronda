-- =============================================================
-- Datos de prueba SOLO para desarrollo (perfil dev).
-- Migración repetible: el placeholder de abajo cambia en cada arranque,
-- así Flyway la vuelve a ejecutar siempre y las fechas quedan en el futuro.
-- ${flyway:timestamp}
-- Coordenadas aproximadas.
-- =============================================================

-- Organizador de prueba. El hash no es BCrypt válido: no puede iniciar sesión.
INSERT INTO usuario (id, email, password_hash, nombre_visible, fecha_nacimiento)
VALUES ('00000000-0000-0000-0000-000000000001', 'organizador@ronda.dev',
        '!sin-login', 'Organizador de prueba', DATE '1990-01-01')
ON CONFLICT (id) DO NOTHING;

-- Lugares públicos de San Telmo, ya aprobados.
INSERT INTO lugar (id, nombre, direccion, barrio, ciudad, lat, lng, tipo, estado)
VALUES
  ('10000000-0000-0000-0000-000000000001', 'Plaza Dorrego',
   'Humberto 1º y Defensa', 'San Telmo', 'Buenos Aires', -34.620600, -58.371300, 'PLAZA', 'APROBADO'),
  ('10000000-0000-0000-0000-000000000002', 'Parque Lezama',
   'Av. Brasil y Defensa', 'San Telmo', 'Buenos Aires', -34.628700, -58.369500, 'PARQUE', 'APROBADO'),
  ('10000000-0000-0000-0000-000000000003', 'Esquina de Mafalda',
   'Defensa y Chile', 'San Telmo', 'Buenos Aires', -34.615600, -58.372500, 'OTRO', 'APROBADO')
ON CONFLICT (id) DO NOTHING;

-- Rondas con fecha relativa a hoy (hora de Buenos Aires).
-- Se actualiza también chat_cierra_en porque la base exige chat_cierra_en > inicio.
INSERT INTO ronda (id, organizador_id, lugar_id, titulo, descripcion, inicio,
                   duracion_min, cupo_maximo, cupo_ocupado, estado, chat_cierra_en)
SELECT v.id,
       '00000000-0000-0000-0000-000000000001'::uuid,
       v.lugar_id,
       v.titulo,
       v.descripcion,
       i.inicio,
       v.duracion_min,
       v.cupo_maximo,
       v.cupo_ocupado,
       'ABIERTA',
       i.inicio + make_interval(mins => v.duracion_min) + INTERVAL '24 hours'
FROM (VALUES
  ('20000000-0000-0000-0000-000000000001'::uuid, '10000000-0000-0000-0000-000000000001'::uuid,
   'Mate y facturas en Dorrego', 'Ronda tranqui para arrancar la tarde.', 1, 17, 120, 8, 2),
  ('20000000-0000-0000-0000-000000000002'::uuid, '10000000-0000-0000-0000-000000000002'::uuid,
   'Atardecer en Lezama', 'Llevá reposera si tenés.', 2, 18, 120, 10, 5),
  ('20000000-0000-0000-0000-000000000003'::uuid, '10000000-0000-0000-0000-000000000003'::uuid,
   'Mate con Mafalda', 'Ideal para quienes recién llegan al barrio.', 3, 16, 90, 6, 3),
  ('20000000-0000-0000-0000-000000000004'::uuid, '10000000-0000-0000-0000-000000000002'::uuid,
   'Ronda de domingo', 'Mate amargo y dulce, para todos los gustos.', 5, 11, 150, 8, 7)
) AS v(id, lugar_id, titulo, descripcion, dias, hora, duracion_min, cupo_maximo, cupo_ocupado)
CROSS JOIN LATERAL (
  SELECT (date_trunc('day', now() AT TIME ZONE 'America/Argentina/Buenos_Aires')
          + make_interval(days => v.dias, hours => v.hora))
         AT TIME ZONE 'America/Argentina/Buenos_Aires' AS inicio
) AS i
ON CONFLICT (id) DO UPDATE
  SET inicio         = EXCLUDED.inicio,
      chat_cierra_en = EXCLUDED.chat_cierra_en;
