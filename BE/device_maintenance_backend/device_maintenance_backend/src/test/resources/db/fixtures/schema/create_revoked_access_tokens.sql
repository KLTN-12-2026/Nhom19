-- Store only SHA-256 digests. Logout revokes the presented token until expiry.
CREATE TABLE revoked_access_tokens (
    token_hash VARCHAR(64) NOT NULL,
    expires_at DATETIME(6) NOT NULL,
    PRIMARY KEY (token_hash),
    INDEX idx_revoked_access_tokens_expiry (expires_at)
) ENGINE=InnoDB;
