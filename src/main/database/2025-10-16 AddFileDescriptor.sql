create sequence file_descriptor_seq start with 50 increment by 1;
alter sequence file_descriptor_seq owner to dss;

create table file_descriptor
(
    id          bigint                   not null,
    version     integer                  not null,
    created_at  timestamp with time zone not null,
    file_size   integer                  not null,
    height      integer,
    system_file boolean                  not null,
    temp_file   boolean                  not null,
    width       integer,
    index_key   varchar(4),
    charset     varchar(32),
    checksum    varchar(32),
    title       varchar(128),
    mime_type   varchar(128),
    filename    varchar(160)             not null,
    primary key (id),
    constraint indexed_file_unique_cs unique (index_key, filename)
);

alter table file_descriptor
    owner to dss;

