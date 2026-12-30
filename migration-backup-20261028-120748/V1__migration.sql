-- recruiter table
CREATE TABLE recruiter (
    id INT IDENTITY(1,1) PRIMARY KEY,
    name VARCHAR(255),
    email VARCHAR(255),
    date_signed_up DATE,
    last_login DATE
);