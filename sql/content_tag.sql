CREATE TABLE content_tag
(
    content_id  BIGINT NOT NULL,
    tag_id      INT NOT NULL,
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (content_id, tag_id),
    CONSTRAINT content_tag_ibfk_1 FOREIGN KEY (content_id) REFERENCES content (id) ON DELETE CASCADE,
    CONSTRAINT content_tag_ibfk_2 FOREIGN KEY (tag_id) REFERENCES tag (tag_id) ON DELETE CASCADE
);

-- Keep the original index
CREATE INDEX tag_id ON content_tag (tag_id);

