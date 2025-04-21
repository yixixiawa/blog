CREATE TABLE user
(
    user_id       INT AUTO_INCREMENT PRIMARY KEY,
    username      VARCHAR(30)  NOT NULL,
    password      VARCHAR(100) NOT NULL,
    email         VARCHAR(100) UNIQUE,
    avatar        VARCHAR(255),
    create_time   DATETIME DEFAULT CURRENT_TIMESTAMP,
    update_time   DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    last_login    DATETIME,
    is_active     BOOLEAN DEFAULT TRUE,
    role          VARCHAR(20) DEFAULT 'user'
);

-- Add unique constraint to prevent duplicate usernames
CREATE UNIQUE INDEX idx_username ON user (username);

