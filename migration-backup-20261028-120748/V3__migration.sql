-- ✅ Update Candidate table: Add name
ALTER TABLE Candidate
ADD name VARCHAR(100);

-- ✅ Update ReferralOffer table: Add release_stage and release_date
ALTER TABLE ReferralOffer
ADD release_stage VARCHAR(100);

ALTER TABLE ReferralOffer
ADD release_date DATETIME;

-- ✅ Create Milestone table (defines stages for an offer)
CREATE TABLE Milestone (
    id BIGINT IDENTITY(1,1) PRIMARY KEY,
    referral_offer_id BIGINT FOREIGN KEY REFERENCES ReferralOffer(id),
    stage_name VARCHAR(100),
    stage_amount VARCHAR(100),
    release_date DATETIME,
    created_date DATETIME,
    updated_date DATETIME,
    is_stage_active BIT
);

-- ✅ Create CandidateMilestone table (tracks candidate stage progress)
CREATE TABLE CandidateMilestone (
    id BIGINT IDENTITY(1,1) PRIMARY KEY,
    candidate_id BIGINT FOREIGN KEY REFERENCES Candidate(id),
    milestone_id BIGINT FOREIGN KEY REFERENCES Milestone(id),
    status VARCHAR(100), -- e.g. "Pending", "Completed", "Paid"
    passed_date DATETIME,
    payout_date DATETIME,
    created_date DATETIME,
    updated_date DATETIME
);