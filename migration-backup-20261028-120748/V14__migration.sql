ALTER TABLE milestone
ADD merchandise_id bigint;

ALTER TABLE ReferralOffer
ADD merchandise_eligibility_period bigint;

Alter TABLE milestone
ADD incentive_type varchar(50);