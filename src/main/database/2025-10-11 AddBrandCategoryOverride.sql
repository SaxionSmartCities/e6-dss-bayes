-- Add brand category to device itself to allow for an override
ALTER TABLE IF EXISTS public.device
    ADD COLUMN brand_category VARCHAR(1),
    ADD CONSTRAINT device_brand_category_check CHECK (brand_category::text = ANY
                                                      (ARRAY ['A'::character varying, 'B'::character varying, 'C'::character varying]::text[]));

