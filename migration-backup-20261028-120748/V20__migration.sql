CREATE TABLE audit_log (
    id BIGINT IDENTITY(1,1) PRIMARY KEY,
    timestamp DATETIME2 NOT NULL DEFAULT SYSUTCDATETIME(),
    user_id BIGINT NULL,
    user_role NVARCHAR(100) NULL,
    action NVARCHAR(200) NOT NULL,
    entity_type NVARCHAR(200) NULL,
    entity_id NVARCHAR(200) NULL,
    before_data NVARCHAR(MAX) NULL,
    after_data NVARCHAR(MAX) NULL,
    description NVARCHAR(MAX) NULL,
    ip_address NVARCHAR(100) NULL,
    request_id NVARCHAR(100) NULL
);
CREATE INDEX idx_auditlog_timestamp ON audit_log (timestamp);
CREATE INDEX idx_auditlog_userid ON audit_log (user_id);
CREATE INDEX idx_auditlog_action ON audit_log (action);