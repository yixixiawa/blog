CREATE TABLE content
(
    id                 BIGINT AUTO_INCREMENT
        PRIMARY KEY,
    create_time        DATETIME                                DEFAULT CURRENT_TIMESTAMP NOT NULL,
    update_time        DATETIME                                DEFAULT CURRENT_TIMESTAMP NOT NULL ON UPDATE CURRENT_TIMESTAMP,
    content            TEXT                                                              NOT NULL,
    title              VARCHAR(100)                                                      NOT NULL,
    view_count         INT                                     DEFAULT 0                 NOT NULL,
    like_count         INT                                     DEFAULT 0                 NULL,
    comment_count      INT                                     DEFAULT 0                 NULL,
    user_id            INT                                                               NOT NULL,
    brief_introduction VARCHAR(255)                                                      NOT NULL,
    status             ENUM ('draft', 'published', 'archived') DEFAULT 'published'       NULL,
    is_top             TINYINT(1)                              DEFAULT 0                 NULL,
    thumbnail_url      VARCHAR(255)                                                      NULL COMMENT '文章缩略图URL',
    cover_image_url    VARCHAR(255)                                                      NULL COMMENT '文章封面图URL',
    constraint content_ibfk_1
        FOREIGN KEY (user_id) REFERENCES user (user_id)
);

CREATE INDEX idx_create_time ON content (create_time);
CREATE INDEX idx_is_top ON content (is_top);
CREATE INDEX idx_status ON content (status);
CREATE INDEX idx_title ON content (title);
CREATE INDEX idx_user_id ON content (user_id);

CREATE INDEX idx_status_create_time ON content (status, create_time);

