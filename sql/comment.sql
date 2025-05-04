use blog;

create table comment
(
    comment_id   bigint auto_increment
        primary key,
    content_id   bigint                                                                    not null,
    user_id      int                                                                       not null,
    parent_id    bigint                                                                    null,
    content      text                                                                      not null,
    create_time  datetime                                        default CURRENT_TIMESTAMP null,
    update_time  datetime                                        default CURRENT_TIMESTAMP null on update CURRENT_TIMESTAMP,
    status       enum ('pending', 'approved', 'spam', 'deleted') default 'approved'        null,
    likes        int                                             default 0                 null comment '点赞数',
    ip_address   varchar(45)                                                               null comment 'IP地址',
    user_agent   varchar(255)                                                              null comment '用户代理信息',
    constraint comment_ibfk_1
        foreign key (content_id) references content (id)
            on delete cascade,
    constraint comment_ibfk_2
        foreign key (user_id) references user (user_id),
    constraint comment_ibfk_3
        foreign key (parent_id) references comment (comment_id)
            on delete set null
);

create index idx_comment_content
    on comment (content_id);

create index idx_comment_parent
    on comment (parent_id);

create index idx_comment_status
    on comment (status);

create index idx_comment_user
    on comment (user_id);

create index idx_comment_time
    on comment (create_time);

create index idx_comment_content_status
    on comment (content_id, status);

