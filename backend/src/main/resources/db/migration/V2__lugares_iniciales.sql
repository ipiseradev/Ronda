-- =============================================================
-- Carga inicial de lugares públicos aprobados (Buenos Aires).
-- Coordenadas de OpenStreetMap (© colaboradores de OpenStreetMap, ODbL).
-- Los dos primeros comparten id con los datos de prueba anteriores,
-- por eso ON CONFLICT: en una base de desarrollo ya existen.
-- =============================================================
INSERT INTO lugar (id, nombre, direccion, barrio, ciudad, lat, lng, tipo, estado)
VALUES
  ('10000000-0000-0000-0000-000000000001', 'Plaza Dorrego',
   'Humberto 1º y Defensa', 'San Telmo', 'Buenos Aires', -34.620492, -58.371781, 'PLAZA', 'APROBADO'),
  ('10000000-0000-0000-0000-000000000002', 'Parque Lezama',
   'Av. Brasil y Defensa', 'San Telmo', 'Buenos Aires', -34.627121, -58.369279, 'PARQUE', 'APROBADO'),
  ('10000000-0000-0000-0000-000000000011', 'Parque Centenario',
   'Av. Díaz Vélez y Av. Patricias Argentinas', 'Caballito', 'Buenos Aires', -34.606537, -58.435565, 'PARQUE', 'APROBADO'),
  ('10000000-0000-0000-0000-000000000012', 'Parque Rivadavia',
   'Av. Rivadavia y Doblas', 'Caballito', 'Buenos Aires', -34.617837, -58.433482, 'PARQUE', 'APROBADO'),
  ('10000000-0000-0000-0000-000000000013', 'Plaza Irlanda',
   'Av. Gaona y Av. Donato Álvarez', 'Caballito', 'Buenos Aires', -34.614657, -58.457826, 'PLAZA', 'APROBADO'),
  ('10000000-0000-0000-0000-000000000014', 'Parque Chacabuco',
   'Av. Asamblea y Emilio Mitre', 'Parque Chacabuco', 'Buenos Aires', -34.633862, -58.442973, 'PARQUE', 'APROBADO'),
  ('10000000-0000-0000-0000-000000000015', 'Parque Las Heras',
   'Av. Las Heras y Av. Coronel Díaz', 'Palermo', 'Buenos Aires', -34.583975, -58.408634, 'PARQUE', 'APROBADO'),
  ('10000000-0000-0000-0000-000000000016', 'Plaza Francia',
   'Av. del Libertador y Av. Pueyrredón', 'Recoleta', 'Buenos Aires', -34.584848, -58.393212, 'PLAZA', 'APROBADO'),
  ('10000000-0000-0000-0000-000000000017', 'Parque Saavedra',
   'Av. García del Río y Pinto', 'Saavedra', 'Buenos Aires', -34.550692, -58.480000, 'PARQUE', 'APROBADO'),
  ('10000000-0000-0000-0000-000000000018', 'Parque de los Patricios',
   'Av. Caseros y Monteagudo', 'Parque Patricios', 'Buenos Aires', -34.638568, -58.407100, 'PARQUE', 'APROBADO')
ON CONFLICT (id) DO NOTHING;
