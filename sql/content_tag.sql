create table content_tag
(
    content_id  bigint                             not null,
    tag_id      int                                not null,
    create_time datetime default CURRENT_TIMESTAMP null,
    primary key (content_id, tag_id),
    constraint content_tag_ibfk_1
        foreign key (content_id) references content (id)
            on delete cascade,
    constraint content_tag_ibfk_2
        foreign key (tag_id) references tag (tag_id)
            on delete cascade
);

create index tag_id
    on content_tag (tag_id);

