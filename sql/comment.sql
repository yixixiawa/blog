USE blog;

CREATE TABLE IF NOT EXISTS comment (
    comment_id BIGINT AUTO_INCREMENT PRIMARY KEY,
    content_id BIGINT NOT NULL,
    user_id INT NOT NULL,
    parent_id BIGINT NULL,
    content TEXT NOT NULL,
    create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    status ENUM(
        'pending',
        'approved',
        'spam',
        'deleted'
    ) NOT NULL DEFAULT 'approved',
    likes INT NOT NULL DEFAULT 0 COMMENT '点赞数',
    ip_address VARCHAR(45) NULL COMMENT 'IP地址',
    user_agent VARCHAR(255) NULL COMMENT '用户代理信息',
    CONSTRAINT comment_ibfk_1 FOREIGN KEY (content_id) REFERENCES content (id) ON DELETE CASCADE ON UPDATE CASCADE,
    CONSTRAINT comment_ibfk_2 FOREIGN KEY (user_id) REFERENCES user (user_id) ON DELETE CASCADE ON UPDATE CASCADE,
    CONSTRAINT comment_ibfk_3 FOREIGN KEY (parent_id) REFERENCES comment (comment_id) ON DELETE SET NULL ON UPDATE CASCADE
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4;

CREATE INDEX idx_comment_content ON comment (content_id);

CREATE INDEX idx_comment_parent ON comment (parent_id);

CREATE INDEX idx_comment_status ON comment (status);

CREATE INDEX idx_comment_user ON comment (user_id);

CREATE INDEX idx_comment_time ON comment (create_time);

CREATE INDEX idx_comment_content_status ON comment (content_id, status);