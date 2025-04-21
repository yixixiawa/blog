CREATE TABLE tag
(
    tag_id      INT AUTO_INCREMENT PRIMARY KEY,
    tag_name    VARCHAR(30) NOT NULL,
    tag_alias   VARCHAR(30),
    description VARCHAR(255),
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    is_active   BOOLEAN DEFAULT TRUE
);

-- Keep the original index
CREATE INDEX idx_tag_name ON tag (tag_name);

-- Add uniqueness constraint to prevent duplicate tags
ALTER TABLE tag ADD CONSTRAINT uk_tag_name UNIQUE (tag_name);

