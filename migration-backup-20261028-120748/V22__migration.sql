----------------------------------------------------------------------
-- V22: Fix all broken foreign keys and restore correct relationships
----------------------------------------------------------------------

ALTER TABLE JobDetail
ALTER COLUMN req_id VARCHAR(255) NOT NULL;



