package nl.saxion.e6.dss.filter;

import nl.saxion.e6.dss.domain.DeviceCategory;

public class DeviceTypeFilter extends BaseFilter {

    private DeviceCategory deviceCategory;
    private String search;

    public DeviceTypeFilter() {
    }

    public DeviceTypeFilter(String sortDir) {
        super(SortDirection.valueOf(sortDir, SortDirection.ASC));
    }

    public DeviceTypeFilter(SortDirection sortDir) {
        super(sortDir);
    }

    public DeviceCategory getDeviceCategory() {
        return deviceCategory;
    }

    public void setDeviceCategory(DeviceCategory deviceCategory) {
        this.deviceCategory = deviceCategory;
    }

    public String getSearch() {
        return search;
    }

    public void setSearch(String search) {
        this.search = search;
    }

    @Override
    public String toString() {
        var builder = new StringBuilder();
        if (search != null) {
            builder.append("q=");
            builder.append(search);
            builder.append(" ");
        }
        if (deviceCategory != null) {
            builder.append("dc=");
            builder.append(deviceCategory);
            builder.append(" ");
        }
        builder.append(super.toString());
        return builder.toString();
    }

}
