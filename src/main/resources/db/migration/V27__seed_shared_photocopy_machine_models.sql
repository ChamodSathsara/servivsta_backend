-- Shared GESTETNER / FINTECH photocopy-machine catalogue.
-- Existing models are reused by model number and receive both company mappings.

INSERT INTO manufacturer (manufacturer_name, is_active, created_at, created_by)
SELECT 'test', TRUE, CURRENT_TIMESTAMP, NULL
WHERE NOT EXISTS (
    SELECT 1 FROM manufacturer WHERE LOWER(manufacturer_name) = LOWER('test')
);

INSERT INTO machine_type (machine_type_name, machine_type_description, is_active)
SELECT 'PHOTOCOPY MACHINE', 'PHOTOCOPY MACHINE', TRUE
WHERE NOT EXISTS (
    SELECT 1 FROM machine_type WHERE LOWER(machine_type_name) = LOWER('PHOTOCOPY MACHINE')
);

CREATE TEMPORARY TABLE tmp_photocopy_model (
    model_number VARCHAR(60) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL PRIMARY KEY
) ENGINE=InnoDB
  DEFAULT CHARACTER SET utf8mb4
  COLLATE utf8mb4_unicode_ci;

INSERT INTO tmp_photocopy_model (model_number) VALUES
('MP2501SP'),
('MP2001L'),
('MP2555SP'),
('MP1800L2'),
('MP1600'),
('MP3054SP'),
('MP2501L'),
('MP3555'),
('M2700'),
('IM2500'),
('MP2001SP'),
('MP1600LE'),
('IR2016'),
('MP5055'),
('MP2554SP'),
('MP6055SP'),
('MP3055SP'),
('MP3053'),
('MP3055'),
('MPW6700SP'),
('MP5054'),
('MP2000L2'),
('2309A'),
('MP7503SP'),
('MP4055'),
('MP2000'),
('MPC2030'),
('MP1500'),
('MP2000LE'),
('MPC3004EXSP'),
('MP4055SP'),
('M2810N'),
('MP3054'),
('MP1800LE'),
('MP2580'),
('MP2510'),
('MP9003SP'),
('DSM615'),
('MPC6004EXSP'),
('IMC6010'),
('MP2000L'),
('MP5055SP'),
('MP3555SP'),
('MP4054SP'),
('1312'),
('AF1113'),
('SP211SF'),
('MP1600L'),
('MP1800'),
('W2401'),
('IM3000'),
('MP2553SP'),
('M2702'),
('MP3354SP'),
('IM3500'),
('MP6054SP'),
('JP750'),
('MPC3504EXSP'),
('JP755'),
('MPC2051');

INSERT INTO machine_model (
    company, manufacturer_id, machine_type_id, model_number, model_name,
    description, is_active, created_at, created_by
)
SELECT
    'GESTETNER',
    manufacturer.manufacturer_id,
    machine_type.machine_type_id,
    requested.model_number,
    requested.model_number,
    requested.model_number,
    TRUE,
    CURRENT_TIMESTAMP,
    NULL
FROM tmp_photocopy_model requested
JOIN (
    SELECT MIN(manufacturer_id) AS manufacturer_id
    FROM manufacturer
    WHERE LOWER(manufacturer_name) = LOWER('test')
) manufacturer ON manufacturer.manufacturer_id IS NOT NULL
JOIN (
    SELECT MIN(machine_type_id) AS machine_type_id
    FROM machine_type
    WHERE LOWER(machine_type_name) = LOWER('PHOTOCOPY MACHINE')
) machine_type ON machine_type.machine_type_id IS NOT NULL
WHERE NOT EXISTS (
    SELECT 1
    FROM machine_model existing
    WHERE LOWER(existing.model_number) = LOWER(requested.model_number)
);

UPDATE machine_model model
JOIN tmp_photocopy_model requested
  ON LOWER(model.model_number) = LOWER(requested.model_number)
JOIN (
    SELECT MIN(manufacturer_id) AS manufacturer_id
    FROM manufacturer
    WHERE LOWER(manufacturer_name) = LOWER('test')
) manufacturer ON manufacturer.manufacturer_id IS NOT NULL
JOIN (
    SELECT MIN(machine_type_id) AS machine_type_id
    FROM machine_type
    WHERE LOWER(machine_type_name) = LOWER('PHOTOCOPY MACHINE')
) machine_type ON machine_type.machine_type_id IS NOT NULL
SET model.manufacturer_id = manufacturer.manufacturer_id,
    model.machine_type_id = machine_type.machine_type_id,
    model.model_name = requested.model_number,
    model.description = requested.model_number,
    model.is_active = TRUE;

INSERT IGNORE INTO machine_model_company (model_id, company)
SELECT model.model_id, company.company
FROM machine_model model
JOIN tmp_photocopy_model requested
  ON LOWER(model.model_number) = LOWER(requested.model_number)
CROSS JOIN (
    SELECT 'GESTETNER' AS company
    UNION ALL
    SELECT 'FINTECH'
) company;

DROP TEMPORARY TABLE tmp_photocopy_model;
