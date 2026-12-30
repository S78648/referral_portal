ALTER TABLE ReferralOffer
ADD CONSTRAINT fk_referral_offer_recruiter
FOREIGN KEY (recruiter_id)
REFERENCES Recruiter(id);
