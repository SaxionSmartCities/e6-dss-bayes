create table device_image
(
    device_id          bigint  not null,
    image_id           bigint  not null,
    rating_plate_image boolean not null,
    primary key (device_id, image_id)
);
alter table device_image
    owner to dss;
alter table if exists device_image
    add constraint di_device_id foreign key (device_id) references device on delete restrict;
alter table if exists device_image
    add constraint di_image_id foreign key (image_id) references file_descriptor on delete cascade;
