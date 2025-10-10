-- Add the device type to the device
-- Device type contains the device category as well, but sometimes the device type cannot be found (yet).
-- That is why this column is optional.
ALTER TABLE IF EXISTS public.device
    ADD COLUMN device_type bigint;
ALTER TABLE IF EXISTS public.device
    ADD CONSTRAINT device_type_fk FOREIGN KEY (device_type)
    REFERENCES public.device_type (id) MATCH SIMPLE
    ON UPDATE NO ACTION
       ON DELETE NO ACTION
    NOT VALID;