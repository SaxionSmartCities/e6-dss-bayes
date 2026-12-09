-- Add a user id to a device to track who has added the device.
alter table device
    add created_by bigint,
    add constraint device_created_by_fk FOREIGN KEY (created_by) REFERENCES public.dss_user (id)
;

update device
set created_by = (select id from dss_user where email_address = 'jreitsma@saxion.nl')
where created_by is null;
alter table device
    ALTER COLUMN created_by SET NOT NULL;

