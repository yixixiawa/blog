CREATE TABLE IF NOT EXISTS content (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    content TEXT NOT NULL,
    title VARCHAR(100) NOT NULL,
    view_count INT NOT NULL DEFAULT 0,
    like_count INT NOT NULL DEFAULT 0,
    comment_count INT NOT NULL DEFAULT 0,
    user_id INT NOT NULL,
    brief_introduction VARCHAR(255) NOT NULL,
    status ENUM(
        'draft',
        'published',
        'archived'
    ) NOT NULL DEFAULT 'published',
    is_top TINYINT(1) NOT NULL DEFAULT 0,
    thumbnail_url VARCHAR(255) DEFAULT NULL COMMENT '文章缩略图URL',
    cover_image_url VARCHAR(255) DEFAULT NULL COMMENT '文章封面图URL',
    CONSTRAINT content_ibfk_1 FOREIGN KEY (user_id) REFERENCES user (user_id) ON DELETE CASCADE ON UPDATE CASCADE,
    INDEX idx_create_time (create_time),
    INDEX idx_is_top (is_top),
    INDEX idx_status (status),
    INDEX idx_title (title),
    INDEX idx_user_id (user_id),
    INDEX idx_status_create_time (status, create_time)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4;