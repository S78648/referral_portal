----------------------------------------------------------------------
-- V22: Fix req_id column length/nullability on JobDetail
----------------------------------------------------------------------

ALTER TABLE JobDetail
ALTER COLUMN req_id TYPE VARCHAR(255),
ALTER COLUMN req_id SET NOT NULL;
