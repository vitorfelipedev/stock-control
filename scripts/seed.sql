-- =============================================================================
-- Seed inicial de dados para desenvolvimento/testes (stock-control)
-- Idempotente: pode ser executado mais de uma vez sem duplicar registros.
-- Futuramente pode ser adaptado como migration Flyway (ex.: V2__seed_data.sql).
-- =============================================================================

CREATE EXTENSION IF NOT EXISTS pgcrypto;

BEGIN;

-- 1. Usuários iniciais (senhas com BCrypt $2a$10$ compatível com Spring Security)
--    - admin@stockcontrol.dev    / admin123    (ADMIN, ativo)
--    - operador@stockcontrol.dev / operador123 (OPERATOR, ativo)
--    - inativo@stockcontrol.dev  / inativo123  (OPERATOR, inativo -> testa 403 Conta desativada)
INSERT INTO users (name, email, password, role, active, created_at)
VALUES
    ('Administrador', 'admin@stockcontrol.dev', crypt('admin123', gen_salt('bf', 10)), 'ADMIN', true, NOW() - INTERVAL '30 days'),
    ('Operador Padrão', 'operador@stockcontrol.dev', crypt('operador123', gen_salt('bf', 10)), 'OPERATOR', true, NOW() - INTERVAL '20 days'),
    ('Operador Inativo', 'inativo@stockcontrol.dev', crypt('inativo123', gen_salt('bf', 10)), 'OPERATOR', false, NOW() - INTERVAL '15 days')
ON CONFLICT (email) DO NOTHING;

-- 2. Produtos iniciais (cobrindo estoque normal, baixo, alto, zerado, max_stock nulo e inativo)
INSERT INTO products (sku, name, description, und, price, quantity, min_stock, max_stock, active, created_at)
VALUES
    ('MON-24-001',   'Monitor 24 Pol Full HD',     'Monitor IPS 75Hz com HDMI e DisplayPort',     'UN',  850.0000,  12.0000,  5.0000,  20.0000, true,  NOW() - INTERVAL '15 days'),
    ('TEC-MEC-002',  'Teclado Mecânico RGB',       'Switch marrom ABNT2 retroiluminado',          'UN',  320.5000,   4.0000, 10.0000,  40.0000, true,  NOW() - INTERVAL '14 days'),
    ('MOU-OPT-003',  'Mouse Sem Fio Ergonômico',   'Sensor óptico 4000 DPI recarregável USB-C',   'UN',  145.9000,   8.0000,  8.0000,  30.0000, true,  NOW() - INTERVAL '13 days'),
    ('CAB-HDMI-004', 'Cabo HDMI 2.1 2m',           'Cabo trançado suporte 4K 120Hz',              'UN',   49.9000,  55.0000, 15.0000,  50.0000, true,  NOW() - INTERVAL '12 days'),
    ('PAP-A4-005',   'Papel Sulfite A4 500fls',    'Resma 75g/m2 branca multiuso',                'CX',   28.5000,  60.0000, 20.0000,  60.0000, true,  NOW() - INTERVAL '11 days'),
    ('CAB-RED-006',  'Cabo de Rede Cat6',          'Cabo UTP 100% cobre vendido por metro',       'MT',    3.7500, 125.5000, 50.0000,     NULL, true,  NOW() - INTERVAL '10 days'),
    ('SSD-NVME-007', 'SSD NVMe 1TB Gen4',          'Leitura 5000MB/s formato M.2 2280',           'UN',  489.0000,   0.0000,  5.0000,  25.0000, true,  NOW() - INTERVAL '9 days'),
    ('IMP-LEG-008',  'Impressora Matricial Legada','Equipamento descontinuado para auditoria',    'UN', 1200.0000,   2.0000,  1.0000,   5.0000, false, NOW() - INTERVAL '20 days')
ON CONFLICT (sku) DO NOTHING;

-- 3. Movimentações de estoque coerentes com o saldo (quantity) de cada produto
WITH seed_movements(sku, user_email, movement_type, qtde, reason, created_at) AS (
    VALUES
        ('MON-24-001',   'admin@stockcontrol.dev',    'IN',   15.0000, 'Compra inicial do fornecedor TechDist',       NOW() - INTERVAL '10 days'),
        ('MON-24-001',   'operador@stockcontrol.dev', 'OUT',   3.0000, 'Saída para pedido corporativo #1024',         NOW() - INTERVAL '4 days'),
        ('TEC-MEC-002',  'admin@stockcontrol.dev',    'IN',   12.0000, 'Reposição de estoque mensal',                 NOW() - INTERVAL '9 days'),
        ('TEC-MEC-002',  'operador@stockcontrol.dev', 'OUT',   8.0000, 'Venda loja física lote #44',                  NOW() - INTERVAL '2 days'),
        ('MOU-OPT-003',  'admin@stockcontrol.dev',    'IN',   10.0000, 'Entrada nota fiscal #8812',                   NOW() - INTERVAL '8 days'),
        ('MOU-OPT-003',  'operador@stockcontrol.dev', 'OUT',   2.0000, 'Uso interno setor administrativo',            NOW() - INTERVAL '3 days'),
        ('CAB-HDMI-004', 'admin@stockcontrol.dev',    'IN',   60.0000, 'Compra promocional em atacado',               NOW() - INTERVAL '7 days'),
        ('CAB-HDMI-004', 'operador@stockcontrol.dev', 'OUT',   5.0000, 'Envio para cliente e-commerce #501',          NOW() - INTERVAL '1 day'),
        ('PAP-A4-005',   'admin@stockcontrol.dev',    'IN',   60.0000, 'Recebimento trimestral de papelaria',         NOW() - INTERVAL '6 days'),
        ('CAB-RED-006',  'admin@stockcontrol.dev',    'IN',  200.0000, 'Compra bobina cabo Cat6 200m',                NOW() - INTERVAL '5 days'),
        ('CAB-RED-006',  'operador@stockcontrol.dev', 'OUT',  74.5000, 'Instalação de rede sala servidores',          NOW() - INTERVAL '12 hours'),
        ('SSD-NVME-007', 'admin@stockcontrol.dev',    'IN',    5.0000, 'Entrada inicial lote SSD Gen4',               NOW() - INTERVAL '6 days'),
        ('SSD-NVME-007', 'operador@stockcontrol.dev', 'OUT',   5.0000, 'Venda completa pedido #1099',                 NOW() - INTERVAL '6 hours'),
        ('IMP-LEG-008',  'admin@stockcontrol.dev',    'IN',    2.0000, 'Inventário inicial equipamento legado',       NOW() - INTERVAL '15 days')
)
INSERT INTO stock_movements (product_id, performed_by_id, movement_type, qtde, reason, created_at)
SELECT p.id, u.id, m.movement_type, m.qtde, m.reason, m.created_at
FROM seed_movements m
JOIN products p ON p.sku = m.sku
JOIN users u ON u.email = m.user_email
WHERE NOT EXISTS (
    SELECT 1
    FROM stock_movements sm
    WHERE sm.product_id = p.id
      AND sm.reason = m.reason
);

COMMIT;
