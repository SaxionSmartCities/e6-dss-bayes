CREATE TABLE public.daily_sequence
(
    date_prefix varchar(5) NOT NULL,
    counter     integer    NOT NULL,
    PRIMARY KEY (date_prefix)
);
-- ALTER TABLE public.daily_sequence
--     OWNER to dss;

ALTER TABLE public.device
    -- Format 25365-0001
    ADD COLUMN tracker_id varchar(10);

ALTER TABLE public.device
    RENAME COLUMN external_id to serial_nr;