INSERT INTO fund (entity_id, fund_name, fund_staus, short_code)
VALUES
    ('E001', 'NexoraRetirement Fund',  'ACTIVE',   'NRF'),
    ('E002', 'NexoraWealth Fund',      'ACTIVE',   'NWF'),
    ('E003', 'NexoraLegacy Fund',      'INACTIVE', 'NLF');

INSERT INTO product_group (fund_id, product_group_name, product_status, short_code)
VALUES
    (1, 'Growth Group',        'ACTIVE',   'GG'),
    (1, 'Conservative Group',  'ACTIVE',   'CG'),
-- NWF groups
    (2, 'Balanced Group',      'ACTIVE',   'BG'),
    (2, 'High Yield Group',    'ACTIVE',   'HYG'),
-- NLF groups (inactive fund → inactive groups)
    (3, 'Legacy Stable Group', 'INACTIVE', 'LSG');

INSERT INTO product (product_group_id, product_name, product_type, product_status, short_code)
VALUES
    (1, 'Growth Accumulation',      'ACCUMULATION', 'ACTIVE',   'GA'),
    (1, 'Growth Pension',           'PENSION',       'ACTIVE',   'GP'),
-- Conservative Group (id=2)
    (2, 'Conservative Accumulation','ACCUMULATION', 'ACTIVE',   'CA'),
    (2, 'Conservative Pension',     'PENSION',       'ACTIVE',   'CP'),
-- Balanced Group (id=3)
    (3, 'Balanced Plus',            'ACCUMULATION', 'ACTIVE',   'BP'),
    (3, 'Balanced Pension',         'PENSION',       'ACTIVE',   'BPE'),
-- High Yield Group (id=4)
    (4, 'High Yield Accumulation',  'ACCUMULATION', 'ACTIVE',   'HYA'),
    (4, 'High Yield Pension',       'PENSION',       'INACTIVE', 'HYP'),
-- Legacy Stable Group (id=5)
    (5, 'Legacy Stable Acc',        'ACCUMULATION', 'INACTIVE', 'LSA');

INSERT INTO investment (product_id, investment_name, investment_status, short_code, selection_method)
VALUES
    (1, 'Australian Equities',        'ACTIVE',   'AE',  'EXACT_DATE'),
    (1, 'International Equities',     'ACTIVE',   'IE',  'NEAREST_DATE'),
    (1, 'Property Index',             'ACTIVE',   'PI',  'EXACT_DATE'),
-- Product 2: Growth Pension
    (2, 'Diversified Growth',         'ACTIVE',   'DG',  'EXACT_DATE'),
    (2, 'Global Infrastructure',      'ACTIVE',   'GI',  'NEAREST_DATE'),
-- Product 3: Conservative Accumulation
    (3, 'Cash Enhanced',              'ACTIVE',   'CE',  'EXACT_DATE'),
    (3, 'Fixed Interest Core',        'ACTIVE',   'FIC', 'EXACT_DATE'),
    (3, 'Short Term Securities',      'ACTIVE',   'STS', 'NEAREST_DATE'),
-- Product 4: Conservative Pension
    (4, 'Capital Stable',             'ACTIVE',   'CS',  'EXACT_DATE'),
    (4, 'Defensive Balanced',         'ACTIVE',   'DB',  'NEAREST_DATE'),
-- Product 5: Balanced Plus
    (5, 'Balanced Growth Index',      'ACTIVE',   'BGI', 'EXACT_DATE'),
    (5, 'ESG Leaders',                'ACTIVE',   'ESG', 'NEAREST_DATE'),
-- Product 6: Balanced Pension
    (6, 'Retirement Income',          'ACTIVE',   'RI',  'EXACT_DATE'),
    (6, 'Lifecycle Conservative',     'ACTIVE',   'LC',  'NEAREST_DATE'),
-- Product 7: High Yield Accumulation
    (7, 'Emerging Markets',           'ACTIVE',   'EM',  'NEAREST_DATE'),
    (7, 'Small Cap Australian',       'ACTIVE',   'SCA', 'EXACT_DATE'),
    (7, 'Tech & Innovation',          'INACTIVE', 'TI',  'EXACT_DATE'),
-- Product 8: High Yield Pension (inactive)
    (8, 'Absolute Return',            'INACTIVE', 'AR',  'EXACT_DATE'),
-- Product 9: Legacy Stable Acc (inactive)
    (9, 'Legacy Bond Portfolio',      'INACTIVE', 'LBP', 'EXACT_DATE');

INSERT INTO unit_price (investment_id, price_date, unit_price)
VALUES
    (1,  '2025-04-25', 2.3450),
    (2,  '2025-04-25', 5.1200),
    (3,  '2025-04-25', 1.8800),
    (4,  '2025-04-25', 3.2100),
    (5,  '2025-04-25', 4.5600),
    (6,  '2025-04-25', 1.0500),
    (7,  '2025-04-25', 1.1200),
    (8,  '2025-04-25', 1.0100),
    (9,  '2025-04-25', 1.5500),
    (10, '2025-04-25', 1.3300),
    (11, '2025-04-25', 2.7800),
    (12, '2025-04-25', 3.1000),
    (13, '2025-04-25', 2.5500),
    (14, '2025-04-25', 1.9900),
    (15, '2025-04-25', 6.4400),
    (16, '2025-04-25', 4.2200);

INSERT INTO investor_account_investment (investment_id, investor_account_id, balance, strategy, units, unit_price_id)
VALUES
    (1,  1, 5000.00, 50.000000, 21.321963, 1),
    (2,  1, 3000.00, 30.000000,  5.860000, 2),
    (3,  1, 2000.00, 20.000000, 10.638000, 3),

    (9,  2, 8000.00, 60.000000, 51.612903, 9),
    (10, 2, 4000.00, 40.000000, 30.075188, 10);