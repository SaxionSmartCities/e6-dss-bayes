package nl.saxion.e6.dss.filter;

import nl.saxion.e6.dss.domain.Brand;
import nl.saxion.e6.dss.domain.DeviceCategory;

public class DeviceFilter extends PeriodFilter {

    private Brand brand;
    private DeviceCategory category;

    public DeviceFilter() {
    }

    public DeviceFilter(String sortDir) {
        super(SortDirection.valueOf(sortDir, SortDirection.ASC));
    }

    public DeviceFilter(SortDirection sortDir) {
        super(sortDir);
    }

    public Brand getBrand() {
        return brand;
    }

    public void setBrand(Brand brand) {
        this.brand = brand;
    }

    public DeviceCategory getCategory() {
        return category;
    }

    public void setCategory(DeviceCategory category) {
        this.category = category;
    }

    @Override
    public String toString() {
        var builder = new StringBuilder();
        if (brand != null) {
            builder.append("b=");
            builder.append(brand.getId());
            builder.append(" ");
        }
        if (category != null) {
            builder.append("c=");
            builder.append(category.getId());
            builder.append(" ");
        }
        builder.append(super.toString());
        return builder.toString();
    }

}
