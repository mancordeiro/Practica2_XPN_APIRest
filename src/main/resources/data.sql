-- =====================================================================
-- Datos de prueba del SGT. Las fechas son RELATIVAS al día de arranque
-- (CURRENT_DATE / NOW()) para que los casos funcionen cualquier día.
-- Ver README_SGT.txt para saber qué datos usar en cada rama del proceso.
-- =====================================================================

-- Usuarios
INSERT INTO usuario (username, email, nombre) VALUES
 ('ana_gamer',   'ana@example.com',   'Ana López'),
 ('luis_pro',    'luis@example.com',  'Luis Fernández'),
 ('marta_rpg',   'marta@example.com', 'Marta Varela'),
 ('pablo_fps',   'pablo@example.com', 'Pablo Rey'),
 ('sofia_indie', 'sofia@example.com', 'Sofía Castro');

-- Juegos
INSERT INTO juego (id, titulo, estudio) VALUES
 ('G01', 'Starfall Odyssey',  'Nebula Forge'),
 ('G02', 'Abyss Runner',      'Deepwater Games'),
 ('G03', 'Kingdom Ledger',    'Crown & Quill'),
 ('G04', 'Neon Drift 2077',   'Synthwave Studio'),
 ('G05', 'Pixel Farm Tales',  'Cozy Bits'),
 ('G06', 'Iron Siege',        'Bastion Interactive');

-- Transacciones para probar el proceso
INSERT INTO transaccion (numero, usuario_username, juego_id, fecha_compra, importe_pagado, horas_jugadas) VALUES
 -- Reembolso automático: 5 días, 1 h, sin compensaciones previas
 ('TX-1001', 'ana_gamer',   'G01', CURRENT_DATE - 5,  29.99, 1.00),
 -- Rechazo automático: el usuario ya tiene 3 compensaciones en 12 meses
 ('TX-1002', 'luis_pro',    'G04', CURRENT_DATE - 3,  49.99, 0.50),
 -- Fuera de plazo (40 días, 30 h): incidencia técnica o excepción según el motivo
 ('TX-1004', 'marta_rpg',   'G02', CURRENT_DATE - 40, 39.99, 30.00),
 -- Fuera de plazo (60 días, 12 h): excepción (revisión manual)
 ('TX-1005', 'marta_rpg',   'G03', CURRENT_DATE - 60, 59.99, 12.00),
 -- Reembolso automático aunque tenga 2 compensaciones recientes (y 1 de hace más de 12 meses)
 ('TX-1006', 'pablo_fps',   'G06', CURRENT_DATE - 2,  19.99, 0.80),
 -- Límites: exactamente 14 días y 1,9 h -> automático
 ('TX-1007', 'sofia_indie', 'G05', CURRENT_DATE - 14, 14.99, 1.90),
 -- Límites: 15 días y 0,5 h -> no automático
 ('TX-1008', 'sofia_indie', 'G01', CURRENT_DATE - 15, 29.99, 0.50),
 -- Límites: 3 días y exactamente 2 h -> no automático (debe ser MENOS de 2 h)
 ('TX-1009', 'sofia_indie', 'G04', CURRENT_DATE - 3,  49.99, 2.00),
 -- Compras antiguas usadas por las compensaciones previas
 ('TX-2001', 'luis_pro',    'G01', CURRENT_DATE - 300, 29.99, 1.00),
 ('TX-2002', 'luis_pro',    'G02', CURRENT_DATE - 200, 39.99, 0.70),
 ('TX-2003', 'luis_pro',    'G05', CURRENT_DATE - 100, 14.99, 1.20),
 ('TX-2004', 'pablo_fps',   'G03', CURRENT_DATE - 450, 59.99, 1.00),
 ('TX-2005', 'pablo_fps',   'G04', CURRENT_DATE - 150, 49.99, 0.40),
 ('TX-2006', 'pablo_fps',   'G05', CURRENT_DATE - 60,  14.99, 1.50);

-- Compensaciones previas
INSERT INTO compensacion (codigo, transaccion_numero, usuario_username, tipo, importe, justificacion, fecha_concesion) VALUES
 -- luis_pro: 3 en los últimos 12 meses -> se le rechaza automáticamente
 ('COMP-PREV-L1', 'TX-2001', 'luis_pro',  'REEMBOLSO_TOTAL',   29.99, 'Compra accidental',     NOW() - INTERVAL '9 months'),
 ('COMP-PREV-L2', 'TX-2002', 'luis_pro',  'CREDITO_MONEDERO',  20.00, 'Excepción aprobada',    NOW() - INTERVAL '6 months'),
 ('COMP-PREV-L3', 'TX-2003', 'luis_pro',  'REEMBOLSO_TOTAL',   14.99, 'Reembolso automático',  NOW() - INTERVAL '3 months'),
 -- pablo_fps: 1 de hace 14 meses (no cuenta) + 2 recientes -> recuento = 2
 ('COMP-PREV-P1', 'TX-2004', 'pablo_fps', 'REEMBOLSO_TOTAL',   59.99, 'Reembolso automático',  NOW() - INTERVAL '14 months'),
 ('COMP-PREV-P2', 'TX-2005', 'pablo_fps', 'REEMBOLSO_PARCIAL', 25.00, 'Excepción aprobada',    NOW() - INTERVAL '5 months'),
 ('COMP-PREV-P3', 'TX-2006', 'pablo_fps', 'REEMBOLSO_TOTAL',   14.99, 'Reembolso automático',  NOW() - INTERVAL '1 month');
