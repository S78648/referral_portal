----------------------------------------------------
-- 1. Drop legacy auto-named constraints if present
----------------------------------------------------

ALTER TABLE ReferralOffer
DROP CONSTRAINT IF EXISTS referraloffer_recruiter_id_fkey;

ALTER TABLE Milestone
DROP CONSTRAINT IF EXISTS milestone_referral_offer_id_fkey;

ALTER TABLE CandidateMilestone
DROP CONSTRAINT IF EXISTS candidatemilestone_candidate_id_fkey;

ALTER TABLE CandidateMilestone
DROP CONSTRAINT IF EXISTS candidatemilestone_milestone_id_fkey;

----------------------------------------------------
-- 2. Add explicit JobDetail(req_id) foreign keys
----------------------------------------------------

ALTER TABLE ReferralOffer
ADD CONSTRAINT fk_referral_offer_reqid
FOREIGN KEY (req_id)
REFERENCES JobDetail(req_id);

ALTER TABLE Transactions
ADD CONSTRAINT fk_transactions_reqid
FOREIGN KEY (req_id)
REFERENCES JobDetail(req_id);

ALTER TABLE DailyPayoutAudit
ADD CONSTRAINT fk_dailypayoutaudit_reqid
FOREIGN KEY (req_id)
REFERENCES JobDetail(req_id);

ALTER TABLE Candidate
ADD CONSTRAINT fk_candidate_reqid
FOREIGN KEY (req_id)
REFERENCES JobDetail(req_id);

----------------------------------------------------
-- 3. Milestone, CandidateMilestone, Merchandise, TransactionHistory relationships
----------------------------------------------------

ALTER TABLE Milestone
ADD CONSTRAINT fk_milestone_referral_offer
FOREIGN KEY (referral_offer_id)
REFERENCES ReferralOffer(id);

ALTER TABLE CandidateMilestone
ADD CONSTRAINT fk_candidate_milestone_candidate
FOREIGN KEY (candidate_id)
REFERENCES Candidate(id);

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

ALTER TABLE TransactionHistory
ADD CONSTRAINT fk_transaction_history_transaction
FOREIGN KEY (transaction_id)
REFERENCES Transactions(id);
