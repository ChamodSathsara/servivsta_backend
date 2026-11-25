-- Run once after a failed V27 attempt, then restart the backend.
-- V27 is idempotent, so any rows committed before the failure are reused.
USE servvista_new;

DELETE FROM flyway_schema_history
WHERE version = '27'
  AND success = 0;

SELECT installed_rank, version, description, success
FROM flyway_schema_history
WHERE version = '27';
