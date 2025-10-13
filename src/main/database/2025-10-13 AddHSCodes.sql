-- Harmonized System translation to UNU-KEYS
CREATE TABLE IF NOT EXISTS public.harmonized_system_codes
(
    hs_code        int                    NOT NULL,
    hs_description character varying(256) NOT NULL,
    unu_key        int                    NOT NULL,
    PRIMARY KEY (hs_code),
    CONSTRAINT hs_unu_ky_fk FOREIGN KEY (unu_key) REFERENCES public.device_category (id) MATCH SIMPLE
);
ALTER TABLE public.harmonized_system_codes
    OWNER TO dss;

CREATE TABLE IF NOT EXISTS public.hs_raw
(
    unu_key         int                    NOT NULL,
    unu_description character varying(256),
    hs_code         int                    NOT NULL,
    hs_chapter      int                    NOT NULL,
    hs_heading      int                    NOT NULL,
    hs_subheading   int                    NOT NULL,
    hs_description  character varying(256) NOT NULL,
    PRIMARY KEY (hs_code),
    CONSTRAINT hs_unu_ky_fk FOREIGN KEY (unu_key) REFERENCES public.device_category (id) MATCH SIMPLE
);

COPY public.hs_raw
    FROM 'E:\\Projects\\Saxion\\E6\\e6-dss-app\\data\\unu-hs-codes.csv'
    WITH (HEADER True, FORMAT csv, DELIMITER ';');

-- Copy the UNU table into our format. Note the splitting of the original description
-- into a display name and an explanation
INSERT INTO harmonized_system_codes (hs_code, hs_description, unu_key)
SELECT hs_code, hs_description, unu_key
FROM hs_raw;
