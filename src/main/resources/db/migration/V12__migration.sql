-- Drop foreign keys referencing JobDetail(req_id) before changing column type
ALTER TABLE Candidate DROP CONSTRAINT IF EXISTS candidate_req_id_fkey;
ALTER TABLE DailyPayoutAudit DROP CONSTRAINT IF EXISTS dailypayoutaudit_req_id_fkey;
ALTER TABLE ReferralOffer DROP CONSTRAINT IF EXISTS referraloffer_req_id_fkey;
ALTER TABLE Transactions DROP CONSTRAINT IF EXISTS transactions_req_id_fkey;

ALTER TABLE JobDetail
ALTER COLUMN req_id TYPE VARCHAR(60) USING req_id::VARCHAR(60);

ALTER TABLE Candidate
ALTER COLUMN req_id TYPE VARCHAR(60) USING req_id::VARCHAR(60);

ALTER TABLE DailyPayoutAudit
ALTER COLUMN req_id TYPE VARCHAR(60) USING req_id::VARCHAR(60);

ALTER TABLE ReferralOffer
ALTER COLUMN req_id TYPE VARCHAR(60) USING req_id::VARCHAR(60);

ALTER TABLE TransactionHistory
ALTER COLUMN req_id TYPE VARCHAR(60) USING req_id::VARCHAR(60);

ALTER TABLE Transactions
ALTER COLUMN req_id TYPE VARCHAR(60) USING req_id::VARCHAR(60);

ALTER TABLE Employee
ADD status VARCHAR(100);
