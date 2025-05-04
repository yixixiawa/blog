create table tag
(
    tag_id        int auto_increment
        primary key,
    tag_name      varchar(30)                          not null,
    tag_alias     varchar(30)                          null,
    description   varchar(255)                         null,
    create_time   datetime   default CURRENT_TIMESTAMP null,
    update_time   datetime   default CURRENT_TIMESTAMP null on update CURRENT_TIMESTAMP,
    is_active     tinyint(1) default 1                 null,
    icon          varchar(255)                         null comment '标签图标',
    color         varchar(20)                          null comment '标签颜色',
    display_order int        default 0                 null comment '显示顺序',
    constraint uk_tag_name
        unique (tag_name)
);

create index idx_tag_name
    on tag (tag_name);

create index idx_tag_active_order
    on tag (is_active, display_order);

