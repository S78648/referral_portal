------------------------------
-- 1️⃣ DROP WRONG FOREIGN KEYS
------------------------------

ALTER TABLE Candidate
DROP CONSTRAINT FK__Candidate__refer__76969D2E;

ALTER TABLE DailyPayoutAudit
DROP CONSTRAINT FK__DailyPayo__candi__08B54D69;

ALTER TABLE PayoutActivity
DROP CONSTRAINT FK__PayoutAct__recru__05D8E0BE;

ALTER TABLE RecruiterActivity
DROP CONSTRAINT FK__Recruiter__recru__797309D9;

ALTER TABLE ReferralOffer
DROP CONSTRAINT FK__ReferralO__recru__7D439ABD;

ALTER TABLE Transactions
DROP CONSTRAINT FK__Transacti__candi__00200768;


----------------------------------------------------
-- 2️⃣ ADD CORRECT FOREIGN KEY RELATIONSHIPS BACK
----------------------------------------------------

-- ReferralOffer → JobDetail(req_id)
ALTER TABLE ReferralOffer
ADD CONSTRAINT fk_referral_offer_reqid
FOREIGN KEY (req_id)
REFERENCES JobDetail(req_id);

-- Transactions → JobDetail(req_id)
ALTER TABLE Transactions
ADD CONSTRAINT fk_transactions_reqid
FOREIGN KEY (req_id)
REFERENCES JobDetail(req_id);

-- DailyPayoutAudit → JobDetail(req_id)
ALTER TABLE DailyPayoutAudit
ADD CONSTRAINT fk_dailypayoutaudit_reqid
FOREIGN KEY (req_id)
REFERENCES JobDetail(req_id);

-- Candidate → JobDetail(req_id)
ALTER TABLE Candidate
ADD CONSTRAINT fk_candidate_reqid
FOREIGN KEY (req_id)
REFERENCES JobDetail(req_id);


----------------------------------------------------
-- 3️⃣ Milestone and CandidateMilestone Relationships
----------------------------------------------------

-- Milestone → ReferralOffer(id)
ALTER TABLE Milestone
ADD CONSTRAINT fk_milestone_referral_offer
FOREIGN KEY (referral_offer_id)
REFERENCES ReferralOffer(id);

-- CandidateMilestone → Candidate(id)
ALTER TABLE CandidateMilestone
ADD CONSTRAINT fk_candidate_milestone_candidate
FOREIGN KEY (candidate_id)
REFERENCES Candidate(id);

-- CandidateMilestone → Milestone(id)
ALTER TABLE CandidateMilestone
ADD CONSTRAINT fk_candidate_milestone_milestone
FOREIGN KEY (milestone_id)
REFERENCES Milestone(id);

ALTER TABLE ReferralOffer
ADD CONSTRAINT fk_referral_offer_merchandise
FOREIGN KEY (merchandise_id)
REFERENCES Merchandise(id);

ALTER TABLE Milestone
ADD CONSTRAINT fk_milestone_merchandise
FOREIGN KEY (merchandise_id)
REFERENCES Merchandise(id);

