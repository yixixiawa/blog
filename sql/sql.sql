use blog;

create table tag
(
    tag_id    int auto_increment
        primary key,
    tag_name  varchar(30) null,
    tag_alias varchar(30) null
);

create index idx_tag_name
    on tag (tag_name);

create table user
(
    user_id  int auto_increment
        primary key,
    username varchar(30)  not null,
    password varchar(100) not null
);

create table content
(
    id                 bigint auto_increment
        primary key,
    create_time        datetime       not null,
    update_time        datetime       not null,
    content            varchar(10000) not null,
    title              varchar(50)    not null,
    view_count         int default 0  not null,
    user_id            int            not null,
    brief_introduction varchar(100)   not null,
    constraint content_ibfk_1
        foreign key (user_id) references user (user_id)
);

create index idx_title
    on content (title);

create index idx_user_id
    on content (user_id);

create table content_tag
(
    content_id bigint not null,
    tag_id     int    not null,
    primary key (content_id, tag_id),
    constraint content_tag_ibfk_1
        foreign key (content_id) references content (id),
    constraint content_tag_ibfk_2
        foreign key (tag_id) references tag (tag_id)
);

create index tag_id
    on content_tag (tag_id);

