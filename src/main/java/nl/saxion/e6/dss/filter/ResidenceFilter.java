package nl.saxion.e6.dss.filter;

public class ResidenceFilter extends BaseFilter {

    /**
     * ResidenceId is used for listing reports
     */
    private Long id;
    private String buildingId;
    private String residenceId;

    public ResidenceFilter() {
    }

    public ResidenceFilter(String sortDir) {
        super(SortDirection.valueOf(sortDir, SortDirection.DESC));
    }

    public ResidenceFilter(String buildingId, String residenceId, String sortDir) {
        super(SortDirection.valueOf(sortDir, SortDirection.DESC));
        this.buildingId = buildingId;
        this.residenceId = residenceId;
    }

    public ResidenceFilter(Long id, String sortDir) {
        super(SortDirection.valueOf(sortDir, SortDirection.DESC));
        this.id = id;
    }

    public ResidenceFilter(Long id, SortDirection sortDir) {
        super(sortDir);
        this.id = id;
    }

    public String getPandId() {
        return buildingId;
    }

    public void setPandId(String buildingId) {
        this.buildingId = buildingId;
    }

    public String getVerblijfsId() {
        return residenceId;
    }

    public void setVerblijfsId(String residenceId) {
        this.residenceId = residenceId;
    }

    public Long getId() {
        return id;
    }

    public void setResidenceId(Long id) {
        this.id = id;
    }

}
