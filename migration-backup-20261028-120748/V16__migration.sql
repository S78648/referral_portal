ALTER TABLE milestone
ADD merchandise_eligibility_period bigint;

ALTER TABLE Employee
ADD role VARCHAR(30);

ALTER TABLE Employee
ADD pending_payout VARCHAR(30);

ALTER TABLE Recruiter
ADD role VARCHAR(30);