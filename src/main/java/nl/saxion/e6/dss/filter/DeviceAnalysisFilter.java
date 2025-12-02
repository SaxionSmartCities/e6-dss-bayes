package nl.saxion.e6.dss.filter;

import nl.saxion.e6.dss.domain.ModelVersion;

public class DeviceAnalysisFilter extends PeriodFilter {

    private ModelVersion version;
    private boolean latestVersion;

    public DeviceAnalysisFilter() {
    }

    public DeviceAnalysisFilter(String sortDir) {
        super(SortDirection.valueOf(sortDir, SortDirection.ASC));
    }

    public DeviceAnalysisFilter(SortDirection sortDir) {
        super(sortDir);
    }

    public ModelVersion getVersion() {
        return version;
    }

    public void setVersion(ModelVersion version) {
        this.version = version;
    }

    public boolean isLatestVersion() {
        return latestVersion;
    }

    public void setLatestVersion(boolean latestVersion) {
        this.latestVersion = latestVersion;
    }

    @Override
    public String toString() {
        var builder = new StringBuilder();
        if (version != null) {
            builder.append("v=");
            builder.append(version.getId());
            builder.append(" ");
        }
        if (latestVersion) {
            builder.append("lv=");
            builder.append(latestVersion);
            builder.append(" ");
        }
        builder.append(super.toString());
        return builder.toString();
    }

}
