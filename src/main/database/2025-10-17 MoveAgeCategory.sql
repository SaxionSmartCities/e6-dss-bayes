-- Move age_category from device_analysis to device
ALTER TABLE device
    ADD COLUMN
        age_category character varying(8) COLLATE pg_catalog."default",
    ADD CONSTRAINT device_age_category_check CHECK (age_category::text =
        ANY (ARRAY [
        'YOUNG'::character varying,
        'MIDLIFE'::character varying,
        'AGING'::character varying,
        'OLD'::character varying,
        'ANTIQUE'::character varying]::text[])
        );

UPDATE device
SET age_category = (SELECT da.age_category FROM device_analysis da WHERE device.id == da.id);

ALTER TABLE device_analysis
    DROP COLUMN age_category;