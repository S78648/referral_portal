ALTER TABLE Candidate
ADD phone_number VARCHAR(50);

ALTER TABLE DailyPayoutAudit
ADD invoice_number VARCHAR(50);

ALTER TABLE ReferralOffer
RENAME COLUMN milestone TO type;
