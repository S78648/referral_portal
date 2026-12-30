ALTER TABLE ReferralOffer
DROP COLUMN release_stage;

ALTER TABLE ReferralOffer
DROP COLUMN release_date;

ALTER TABLE Milestone
DROP COLUMN is_stage_active;

ALTER TABLE Milestone
DROP COLUMN release_date;

ALTER TABLE JobDetail
ADD country VARCHAR(100);

ALTER TABLE Employee
ADD country VARCHAR(100);
