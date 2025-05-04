CREATE TABLE user
(
    user_id      INT AUTO_INCREMENT
        PRIMARY KEY,
    username     VARCHAR(30)                           NOT NULL,
    password     VARCHAR(100)                          NOT NULL,
    email        VARCHAR(100)                          NULL,
    avatar       VARCHAR(255)                          NULL,
    create_time  DATETIME    DEFAULT CURRENT_TIMESTAMP NULL,
    update_time  DATETIME    DEFAULT CURRENT_TIMESTAMP NULL ON UPDATE CURRENT_TIMESTAMP,
    last_login   DATETIME                              NULL,
    is_active    TINYINT(1)  DEFAULT 1                 NULL,
    role         VARCHAR(20) DEFAULT 'user'            NULL,
    display_name VARCHAR(50)                           NULL COMMENT '显示名称',
    bio          TEXT                                  NULL COMMENT '用户简介',
    website      VARCHAR(255)                          NULL COMMENT '个人网站',
    social_links JSON                                  NULL COMMENT '社交媒体链接',
    CONSTRAINT email
        UNIQUE (email),
    CONSTRAINT idx_username
        UNIQUE (username)
);

CREATE INDEX idx_role ON user (role);
CREATE INDEX idx_active ON user (is_active);

