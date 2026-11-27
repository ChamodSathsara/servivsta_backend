-- High-volume machine models required by the FINTECH outright MA import workbook.
-- Each model is available to both GESTETNER and FINTECH.

INSERT INTO manufacturer (manufacturer_name, is_active, created_at, created_by)
SELECT 'test', TRUE, CURRENT_TIMESTAMP, NULL
WHERE NOT EXISTS (
    SELECT 1 FROM manufacturer
    WHERE LOWER(manufacturer_name) COLLATE utf8mb4_unicode_ci = 'test' COLLATE utf8mb4_unicode_ci
);

INSERT INTO machine_type (machine_type_name, machine_type_description, is_active)
SELECT 'PHOTOCOPY MACHINE', 'PHOTOCOPY MACHINE', TRUE
WHERE NOT EXISTS (
    SELECT 1 FROM machine_type
    WHERE LOWER(machine_type_name) COLLATE utf8mb4_unicode_ci = 'photocopy machine' COLLATE utf8mb4_unicode_ci
);

CREATE TEMPORARY TABLE tmp_fintech_ma_model (
    model_number VARCHAR(60) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL PRIMARY KEY
) ENGINE=InnoDB DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

INSERT INTO tmp_fintech_ma_model (model_number) VALUES
('AR6020NV'),
('AR6020N'),
('ATMMXM264N'),
('M7100DW'),
('ATMMX264N'),
('AR6026N'),
('MXM264N-110V'),
('MXM265NV'),
('AR6020V'),
('ATM-MXM266N'),
('ATM-MXM314N'),
('MX-M266N-110V'),
('AR5618N'),
('AR5618'),
('B900/ E211'),
('GQ 72'),
('MX-M264FP-110V'),
('AR6026NV'),
('BP10C20Z'),
('AR5620V'),
('YFM118E-1');

INSERT INTO machine_model (
    company, manufacturer_id, machine_type_id, model_number, model_name,
    description, is_active, created_at, created_by
)
SELECT
    'GESTETNER', manufacturer.manufacturer_id, machine_type.machine_type_id,
    requested.model_number, requested.model_number, requested.model_number,
    TRUE, CURRENT_TIMESTAMP, NULL
FROM tmp_fintech_ma_model requested
JOIN (
    SELECT MIN(manufacturer_id) AS manufacturer_id FROM manufacturer
    WHERE LOWER(manufacturer_name) COLLATE utf8mb4_unicode_ci = 'test' COLLATE utf8mb4_unicode_ci
) manufacturer ON manufacturer.manufacturer_id IS NOT NULL
JOIN (
    SELECT MIN(machine_type_id) AS machine_type_id FROM machine_type
    WHERE LOWER(machine_type_name) COLLATE utf8mb4_unicode_ci = 'photocopy machine' COLLATE utf8mb4_unicode_ci
) machine_type ON machine_type.machine_type_id IS NOT NULL
WHERE NOT EXISTS (
    SELECT 1 FROM machine_model existing
    WHERE LOWER(existing.model_number) COLLATE utf8mb4_unicode_ci
        = LOWER(requested.model_number) COLLATE utf8mb4_unicode_ci
);

UPDATE machine_model model
JOIN tmp_fintech_ma_model requested
  ON LOWER(model.model_number) COLLATE utf8mb4_unicode_ci
     = LOWER(requested.model_number) COLLATE utf8mb4_unicode_ci
JOIN (
    SELECT MIN(manufacturer_id) AS manufacturer_id FROM manufacturer
    WHERE LOWER(manufacturer_name) COLLATE utf8mb4_unicode_ci = 'test' COLLATE utf8mb4_unicode_ci
) manufacturer ON manufacturer.manufacturer_id IS NOT NULL
JOIN (
    SELECT MIN(machine_type_id) AS machine_type_id FROM machine_type
    WHERE LOWER(machine_type_name) COLLATE utf8mb4_unicode_ci = 'photocopy machine' COLLATE utf8mb4_unicode_ci
) machine_type ON machine_type.machine_type_id IS NOT NULL
SET model.manufacturer_id = manufacturer.manufacturer_id,
    model.machine_type_id = machine_type.machine_type_id,
    model.model_name = requested.model_number,
    model.description = requested.model_number,
    model.is_active = TRUE;

INSERT IGNORE INTO machine_model_company (model_id, company)
SELECT model.model_id, requested_company.company
FROM machine_model model
JOIN tmp_fintech_ma_model requested
  ON LOWER(model.model_number) COLLATE utf8mb4_unicode_ci
     = LOWER(requested.model_number) COLLATE utf8mb4_unicode_ci
CROSS JOIN (
    SELECT 'GESTETNER' AS company
    UNION ALL SELECT 'FINTECH'
) requested_company;

DROP TEMPORARY TABLE tmp_fintech_ma_model;
