-- V4__alter_jobdetail_add_columns.sql
ALTER TABLE JobDetail
ADD location VARCHAR(255);
ALTER TABLE JobDetail
ADD job_mode VARCHAR(50);   -- e.g., Remote, Onsite, Hybrid
ALTER TABLE JobDetail
ADD job_type VARCHAR(50);           -- e.g., Full-time, Part-time
ALTER TABLE JobDetail
ADD  position VARCHAR(100);
ALTER TABLE JobDetail
ADD salary_min DECIMAL(10,2);
ALTER TABLE JobDetail
ADD salary_max DECIMAL(10,2);
