INSERT INTO public.brand_category_model(id, start_time, end_time, brand_category, weibull_scale_factor,
                                        weibull_shape_factor)
VALUES (1, current_timestamp, null, 'A', 1.3, 1.25);
INSERT INTO public.brand_category_model(id, start_time, end_time, brand_category, weibull_scale_factor,
                                        weibull_shape_factor)
VALUES (2, current_timestamp, null, 'B', 1.0, 1.0);
INSERT INTO public.brand_category_model(id, start_time, end_time, brand_category, weibull_scale_factor,
                                        weibull_shape_factor)
VALUES (3, current_timestamp, null, 'C', 0.77, 0.8);

DROP TABLE IF EXISTS public.unu_keys;
CREATE TABLE IF NOT EXISTS public.unu_keys
(
    unu_key       bigint                                              NOT NULL,
    description   character varying(256) COLLATE pg_catalog."default" NOT NULL,
    category_eu6  character varying(64) COLLATE pg_catalog."default"  NOT NULL,
    category_eu10 character varying(64) COLLATE pg_catalog."default"  NOT NULL,
    shape         character varying(8)                                NOT NULL,
    scale         character varying(8)                                NOT NULL,
    standard      character varying(1) COLLATE pg_catalog."default"   NOT NULL,
    CONSTRAINT unu_keys_pkey PRIMARY KEY (unu_key)
);

COPY public.unu_keys
    FROM 'E:\\Projects\\Saxion\\E6\\e6-dss-app\\data\\unu-keys.csv'
    WITH (HEADER True, FORMAT csv, DELIMITER ';');

-- Copy the UNU table into our format. Note the splitting of the original description
-- into a display name and an explanation
INSERT INTO device_category (id, display_name, explanation, category_eu6, category_eu10, standard)
SELECT unu_key,
       trim(split_part(description, '(', 1)),
       '(' || trim(split_part(description, '(', 2)),
       trim(category_eu6),
       trim(category_eu10),
       standard = 'Y'
FROM unu_keys;

-- Fix the case where the original UNU table did not contain an example.
UPDATE device_category
SET explanation = ''
WHERE explanation = '(';

-- Instead of messing with the locale we just replace the ',' with a '.'.
INSERT INTO device_category_model (id, start_time, weibull_shape, weibull_scale, device_category)
SELECT unu_key,
       current_timestamp,
       to_number(replace(shape, ',', '.'), '999.99'),
       to_number(replace(scale, ',', '.'), '999.99'),
       unu_key
FROM unu_keys;
--DROP TABLE IF EXISTS public.unu_keys;

COPY public.ords_product_category (id, name, description, device_category)
    FROM 'E:\\Projects\\Saxion\\E6\\e6-dss-app\\data\\ords_product_category_unu_key_map.csv'
    WITH (HEADER True, FORMAT csv, DELIMITER ';');

DROP TABLE IF EXISTS public.brand_raw;
CREATE TABLE IF NOT EXISTS public.brand_raw
(
    brand          character varying(32) COLLATE pg_catalog."default" NOT NULL,
    brand_category character varying(1) COLLATE pg_catalog."default"  NOT NULL,
    CONSTRAINT raw_brand_pkey PRIMARY KEY (brand),
    CONSTRAINT brand_unique UNIQUE (brand),
    CONSTRAINT brad_category_check CHECK (brand_category IN ('A', 'B', 'C'))
);

COPY public.brand_raw (brand, brand_category)
    FROM 'E:\\Projects\\Saxion\\E6\\e6-dss-app\\data\\ord_brands.csv'
    WITH (HEADER True, FORMAT csv, DELIMITER ';');

INSERT INTO brand (id, name, display_name, brand_category)
SELECT nextval('brand_seq'), replace(lower(brand), ' ', ''), trim(brand), trim(brand_category)
FROM brand_raw;

DROP TABLE IF EXISTS public.brand_raw;

INSERT INTO model_version (id, model_timestamp, version_id, description)
VALUES (nextval('model__version_seq'), current_timestamp, 1, 'Initial version');

INSERT INTO model_parameter_set (id, start_time, default_warranty_months, default_weibull_scale, default_weibull_shape,
                                 max_fail_in_warranty_chance, min_saleability_good_chance, min_spare_parts_good_chance)
VALUES (nextval('model_parameter_set_seq'), current_timestamp, 6, 10.0, 2.0,
        0.075, 0.50, 0.50);

DROP TABLE IF EXISTS public.device_type_raw;
CREATE TABLE IF NOT EXISTS public.device_type_raw
(
    unu_key     bigint                                             NOT NULL,
    device_type character varying(64) COLLATE pg_catalog."default" NOT NULL,
    CONSTRAINT device_type_unique UNIQUE (device_type)
);

COPY public.device_type_raw (unu_key, device_type)
    FROM 'E:\\Projects\\Saxion\\E6\\e6-dss-app\\data\\unukeys-products.csv'
    WITH (HEADER True, FORMAT csv, DELIMITER ';');

INSERT INTO device_type (id, name, display_name, device_category)
SELECT nextval('device_type_seq'), replace(lower(device_type), ' ', ''), device_type, unu_key
FROM device_type_raw;

--DROP TABLE IF EXISTS public.device_type_raw;
