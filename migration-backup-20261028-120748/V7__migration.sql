ALTER TABLE Candidate
ADD phone_number VARCHAR(50);

ALTER TABLE DailyPayoutAudit
ADD invoice_number VARCHAR(50);

EXEC sp_rename 'ReferralOffer.milestone', 'type', 'COLUMN';
