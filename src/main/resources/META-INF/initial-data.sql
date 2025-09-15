INSERT INTO public.brand_category(name, display_name)
VALUES ('A', 'High quality');
INSERT INTO public.brand_category(name, display_name)
VALUES ('B', 'Standard quality');
INSERT INTO public.brand_category(name, display_name)
VALUES ('C', 'Budget quality');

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
    id            bigint                                              NOT NULL,
    description   character varying(256) COLLATE pg_catalog."default" NOT NULL,
    category_eu6  character varying(64) COLLATE pg_catalog."default"  NOT NULL,
    category_eu10 character varying(64) COLLATE pg_catalog."default"  NOT NULL,
    shape         character varying(8)                                NOT NULL,
    scale         character varying(8)                                NOT NULL,
    standard      character varying(1) COLLATE pg_catalog."default"   NOT NULL,
    CONSTRAINT unu_keys_pkey PRIMARY KEY (id)
);

COPY public.unu_keys
    FROM 'E:\\Projects\\Saxion\\E6\\e6-dss-app\\data\\unu-keys.csv'
    WITH (HEADER True, FORMAT csv, DELIMITER ';');

INSERT INTO device_category (id, description, category_eu6, category_eu10, standard)
SELECT id, description, category_eu6, category_eu10, standard = 'Y'
FROM unu_keys;

INSERT INTO device_category_model (id, start_time, weibull_shape, weibull_scale, device_category)
SELECT id,
       current_timestamp,
       to_number(shape, '9DS'),
       to_number(scale, '99DS'),
       id
FROM unu_keys;

DROP TABLE IF EXISTS public.unu_keys;

COPY public.ords_product_category (id, name, description, device_category)
    FROM 'E:\\Projects\\Saxion\\E6\\e6-dss-app\\data\\ords_product_category_unu_key_map.csv'
    WITH (HEADER True, FORMAT csv, DELIMITER ';');
