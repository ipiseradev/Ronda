-- =============================================================
-- Datos de prueba SOLO para desarrollo (perfil dev).
-- Migración repetible: el placeholder de abajo cambia en cada arranque,
-- así Flyway la vuelve a ejecutar siempre y las fechas quedan en el futuro.
-- ${flyway:timestamp}
-- Coordenadas aproximadas.
-- =============================================================

-- Cuentas de prueba. Todas usan la contraseña "ronda1234":
--   organizador@ronda.dev (organiza las rondas), admin@ronda.dev (rol ADMIN)
--   y vecino1@ronda.dev a vecino6@ronda.dev.
INSERT INTO usuario (id, email, password_hash, nombre_visible, fecha_nacimiento, rol)
SELECT v.id, v.email, '$2a$10$7.Z.kRpMpDsn62gycNF/X.7LJJsIb9Ra6u1tINYvulLW6JL96wZJ6', v.nombre, DATE '1990-01-01', v.rol
FROM (
  SELECT '00000000-0000-0000-0000-000000000001'::uuid, 'organizador@ronda.dev', 'Organizador de prueba', 'USUARIO'
  UNION ALL
  SELECT '00000000-0000-0000-0000-000000000002'::uuid, 'admin@ronda.dev', 'Admin de prueba', 'ADMIN'
  UNION ALL
  SELECT ('00000000-0000-0000-0000-00000000001' || n)::uuid, 'vecino' || n || '@ronda.dev', 'Vecino ' || n, 'USUARIO'
  FROM generate_series(1, 6) AS n
) AS v(id, email, nombre, rol)
ON CONFLICT (id) DO UPDATE SET password_hash = EXCLUDED.password_hash;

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
      chat_cierra_en = EXCLUDED.chat_cierra_en,
      -- Si el backend la finalizó en días anteriores, vuelve a estar abierta.
      estado         = CASE WHEN ronda.estado = 'FINALIZADA' THEN 'ABIERTA' ELSE ronda.estado END;

-- Quién va a cada ronda: el organizador y los primeros vecinos. Solo la primera vez.
INSERT INTO participacion (id, ronda_id, usuario_id, rol)
SELECT md5(r.id::text || u.id::text)::uuid, r.id, u.id,
       CASE WHEN u.id = r.organizador_id THEN 'ORGANIZADOR' ELSE 'PARTICIPANTE' END
FROM (VALUES
  ('20000000-0000-0000-0000-000000000001'::uuid, 1),
  ('20000000-0000-0000-0000-000000000002'::uuid, 4),
  ('20000000-0000-0000-0000-000000000003'::uuid, 2),
  ('20000000-0000-0000-0000-000000000004'::uuid, 6)
) AS v(ronda_id, vecinos)
JOIN ronda r ON r.id = v.ronda_id
JOIN usuario u ON u.id = r.organizador_id
  OR u.email IN (SELECT 'vecino' || n || '@ronda.dev' FROM generate_series(1, v.vecinos) AS n)
ON CONFLICT DO NOTHING;

UPDATE ronda r
SET cupo_ocupado = (SELECT count(*) FROM participacion p WHERE p.ronda_id = r.id AND p.estado = 'ACTIVA')
WHERE r.id::text LIKE '20000000-0000-0000-0000-%';
