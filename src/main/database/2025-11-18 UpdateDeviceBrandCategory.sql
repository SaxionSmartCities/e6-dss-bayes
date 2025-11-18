UPDATE device
SET brand_category = (select b.brand_category from brand b where b.id = device.brand)
WHERE device.brand_category is null;

ALTER TABLE device
    ALTER COLUMN brand_category SET NOT NULL;