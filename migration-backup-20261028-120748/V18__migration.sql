-- Create User master table
CREATE TABLE users (
    id BIGINT IDENTITY(1,1) PRIMARY KEY,
    user_id bigint null              -- relate to table employeeId,recruiterId
    name NVARCHAR(255) NOT NULL,
    email NVARCHAR(255) NOT NULL UNIQUE,
    country NVARCHAR(100) NULL,
    role NVARCHAR(50) NULL,          -- employee, recruiter, admin
    status NVARCHAR(50) NULL,
    created_date DATE,
    updated_date DATE
);