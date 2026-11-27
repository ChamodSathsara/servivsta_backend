-- Remaining machine models required by the FINTECH outright MA import workbook.
-- Every requested model is available to both GESTETNER and FINTECH.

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

CREATE TEMPORARY TABLE tmp_remaining_fintech_ma_model (
    model_number VARCHAR(60) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL PRIMARY KEY
) ENGINE=InnoDB DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

INSERT INTO tmp_remaining_fintech_ma_model (model_number) VALUES
('ATM-MXM354N'),
('MXM314N'),
('6300'),
('AR7024'),
('DX2500N'),
('MXM315NV'),
('AR5623N'),
('MXM265N'),
('MIB 9'),
('MXM264N'),
('ATM-MXM314NV'),
('ATMMXM265N'),
('BP20C20Z'),
('MXM354N'),
('SC 8100'),
('AR6023N'),
('BROTHER'),
('MX-M315NV'),
('MX-M4071'),
('AR6020D'),
('ATMMXM354'),
('ATMMXM502N'),
('BP30C25'),
('MX1810U'),
('MXM5051'),
('AR5516'),
('AR55618'),
('AR5623NV'),
('AR6031N'),
('ATM-MXB382'),
('ATMMXM282N'),
('BP20C20'),
('BP20C25'),
('BP50C45'),
('FO-51'),
('KX-FT983CX-B'),
('M3180 EPSON PRINTER'),
('MX-M316N'),
('MX-M316N-110V'),
('MXM264-110V'),
('MXM266N'),
('MXM364N'),
('MXM502N'),
('MXM5050'),
('P B 6300'),
('SC 1500UV'),
('SC303'),
('YFM118E-II');

INSERT INTO machine_model (
    company, manufacturer_id, machine_type_id, model_number, model_name,
    description, is_active, created_at, created_by
)
SELECT
    'GESTETNER', manufacturer.manufacturer_id, machine_type.machine_type_id,
    requested.model_number, requested.model_number, requested.model_number,
    TRUE, CURRENT_TIMESTAMP, NULL
FROM tmp_remaining_fintech_ma_model requested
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
JOIN tmp_remaining_fintech_ma_model requested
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
JOIN tmp_remaining_fintech_ma_model requested
  ON LOWER(model.model_number) COLLATE utf8mb4_unicode_ci
     = LOWER(requested.model_number) COLLATE utf8mb4_unicode_ci
CROSS JOIN (
    SELECT 'GESTETNER' AS company
    UNION ALL SELECT 'FINTECH'
) requested_company;

DROP TEMPORARY TABLE tmp_remaining_fintech_ma_model;
