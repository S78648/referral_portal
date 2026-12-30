-- Step 1: Clean invalid payout values
UPDATE Employee
SET payout = NULL
WHERE TRY_CAST(NULLIF(LTRIM(RTRIM(payout)), '') AS DECIMAL(15,2)) IS NULL
  AND payout IS NOT NULL;

-- Step 2: Clean invalid possible_payout values
UPDATE Employee
SET possible_payout = NULL
WHERE TRY_CAST(NULLIF(LTRIM(RTRIM(possible_payout)), '') AS DECIMAL(15,2)) IS NULL
  AND possible_payout IS NOT NULL;

-- Step 3: Convert both columns to DECIMAL(15,2)
ALTER TABLE Employee ALTER COLUMN payout DECIMAL(15,2);
ALTER TABLE Employee ALTER COLUMN possible_payout DECIMAL(15,2);
ALTER TABLE Employee ALTER COLUMN pending_payout DECIMAL(15,2);

