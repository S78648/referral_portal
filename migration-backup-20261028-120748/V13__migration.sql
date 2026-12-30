CREATE TABLE Merchandise (
    id BIGINT IDENTITY(1,1) PRIMARY KEY,
    name VARCHAR(255),
    created_at DATETIME,
    updated_at DATETIME
);

ALTER TABLE ReferralOffer
ADD merchandise_id bigint;

ALTER TABLE ReferralOffer
ADD time_period bigint;

ALTER TABLE ReferralOffer
ADD program_name varchar(50);

ALTER TABLE ReferralOffer
ADD incentive_type varchar(50);

