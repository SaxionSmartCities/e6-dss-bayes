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

-- Add file descriptor to device.
-- A delete cascade is not possible because the file the descriptor is referring to must also be removed.
-- So, the software should take of the removal of the file descriptor.
alter table device
    add rating_plate_fd bigint
        references file_descriptor (id) MATCH SIMPLE
            ON UPDATE NO ACTION
            ON DELETE RESTRICT,
    add photo_1_fd      bigint
        references file_descriptor (id) MATCH SIMPLE
            ON UPDATE NO ACTION
            ON DELETE RESTRICT,
    add photo_2_fd      bigint
        references file_descriptor (id) MATCH SIMPLE
            ON UPDATE NO ACTION
            ON DELETE RESTRICT,
    add photo_3_fd      bigint
        references file_descriptor (id) MATCH SIMPLE
            ON UPDATE NO ACTION
            ON DELETE RESTRICT;

