DROP TABLE IF EXISTS recruiter;

CREATE TABLE Employee (
 id BIGINT IDENTITY(1,1) PRIMARY KEY,
 name VARCHAR(255),
 email VARCHAR(255),
 position VARCHAR(255),
 total_referrals BIGINT,
 total_hired BIGINT,
 rejected BIGINT,
 payout VARCHAR(100),
 possible_payout VARCHAR(100),
 created_date DATETIME ,
 updated_date DATETIME
);


CREATE TABLE Recruiter (
 id BIGINT IDENTITY(1,1) PRIMARY KEY,
 name VARCHAR(255),
 email VARCHAR(255),
 date_signedUp DATE,
 last_login DATE,
 created_date DATETIME ,
 updated_date DATETIME
);


CREATE TABLE JobDetail (
 id BIGINT IDENTITY(1,1),
 req_id BIGINT PRIMARY KEY,
 job_name VARCHAR(255),
 created_date DATETIME ,
 updated_date DATETIME
);

CREATE TABLE Candidate (
 id BIGINT IDENTITY(1,1) PRIMARY KEY,
 email VARCHAR(255),
 req_id BIGINT FOREIGN KEY REFERENCES JobDetail(req_id),
 date_referred DATE,
 applied BIT,
 stage VARCHAR(100),
 referrer_id BIGINT FOREIGN KEY REFERENCES Employee(id),
 created_date DATETIME ,
 updated_date DATETIME
);


CREATE TABLE RecruiterActivity (
 id BIGINT PRIMARY KEY,
 recruiter_id BIGINT FOREIGN KEY REFERENCES Recruiter(id),
 activity VARCHAR(255),
 date DATETIME,
 created_date DATETIME ,
 updated_date DATETIME
);


CREATE TABLE ReferralOffer (
 id BIGINT IDENTITY(1,1) PRIMARY KEY,
 req_id BIGINT FOREIGN KEY REFERENCES JobDetail(req_id),
 offer_type VARCHAR(100),
 amount DECIMAL(10,2),
 milestone VARCHAR(255),
 start_date DATE,
 end_date DATE,
 recruiter_id BIGINT FOREIGN KEY REFERENCES Recruiter(id),
 status VARCHAR(100),
 created_date DATETIME ,
 updated_date DATETIME
);


CREATE TABLE Transactions (
 id BIGINT IDENTITY(1,1) PRIMARY KEY,
 candidate_id BIGINT FOREIGN KEY REFERENCES Candidate(id),
 req_id BIGINT FOREIGN KEY REFERENCES JobDetail(req_id),
 candidate_stage VARCHAR(100),
 current_milestone VARCHAR(100),
 total_amount VARCHAR(100),
 paid_amount VARCHAR(100),
 due_amount VARCHAR(100),
 last_transaction_date DATE,
 created_date DATETIME ,
 updated_date DATETIME
);



CREATE TABLE TransactionHistory (
 id BIGINT FOREIGN KEY REFERENCES Transactions(id),
 candidate_id BIGINT,
 req_id BIGINT,
 candidate_stage VARCHAR(100),
 current_milestone VARCHAR(100),
 total_amount VARCHAR(100),
 paid_amount VARCHAR(100),
 due_amount VARCHAR(100),
 last_transaction_date DATE,
 created_date DATETIME ,
 updated_date DATETIME
);


CREATE TABLE PayoutActivity (
 id BIGINT IDENTITY(1,1) PRIMARY KEY,
 fileLink VARCHAR(255),
 date DATETIME,
 recruiter_id BIGINT FOREIGN KEY REFERENCES Recruiter(id),
 type VARCHAR(100),
 created_date DATETIME ,
 updated_date DATETIME
);

CREATE TABLE DailyPayoutAudit (
 id BIGINT IDENTITY(1,1) PRIMARY KEY,
 date DATETIME,
 candidate_id BIGINT FOREIGN KEY REFERENCES Candidate(id),
 req_id BIGINT FOREIGN KEY REFERENCES JobDetail(req_id),
 amount_due VARCHAR(255),
 created_date DATETIME ,
 updated_date DATETIME
);





