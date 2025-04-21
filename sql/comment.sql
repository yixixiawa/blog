CREATE TABLE comment
(
    comment_id   BIGINT AUTO_INCREMENT PRIMARY KEY,
    content_id   BIGINT NOT NULL,
    user_id      INT NOT NULL,
    parent_id    BIGINT,
    content      TEXT NOT NULL,
    create_time  DATETIME DEFAULT CURRENT_TIMESTAMP,
    update_time  DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    status       ENUM('pending', 'approved', 'spam', 'deleted') DEFAULT 'approved',
    CONSTRAINT comment_ibfk_1 FOREIGN KEY (content_id) REFERENCES content (id) ON DELETE CASCADE,
    CONSTRAINT comment_ibfk_2 FOREIGN KEY (user_id) REFERENCES user (user_id),
    CONSTRAINT comment_ibfk_3 FOREIGN KEY (parent_id) REFERENCES comment (comment_id) ON DELETE SET NULL
);

CREATE INDEX idx_comment_content ON comment (content_id);
CREATE INDEX idx_comment_user ON comment (user_id);
CREATE INDEX idx_comment_parent ON comment (parent_id);
CREATE INDEX idx_comment_status ON comment (status);
