-- Step 1: Clean invalid payout values
UPDATE Employee
SET payout = NULL
WHERE payout IS NOT NULL
  AND BTRIM(payout) !~ '^[+-]?([0-9]+(\.[0-9]+)?|\.[0-9]+)$';

-- Step 2: Clean invalid possible_payout values
UPDATE Employee
SET possible_payout = NULL
WHERE possible_payout IS NOT NULL
  AND BTRIM(possible_payout) !~ '^[+-]?([0-9]+(\.[0-9]+)?|\.[0-9]+)$';

-- Step 3: Clean invalid pending_payout values
UPDATE Employee
SET pending_payout = NULL
WHERE pending_payout IS NOT NULL
  AND BTRIM(pending_payout) !~ '^[+-]?([0-9]+(\.[0-9]+)?|\.[0-9]+)$';

-- Step 4: Convert payout columns to BIGINT to match Employee entity (Long)
ALTER TABLE Employee
    ALTER COLUMN payout TYPE BIGINT USING ROUND(payout::NUMERIC)::BIGINT,
    ALTER COLUMN possible_payout TYPE BIGINT USING ROUND(possible_payout::NUMERIC)::BIGINT,
    ALTER COLUMN pending_payout TYPE BIGINT USING ROUND(pending_payout::NUMERIC)::BIGINT;
