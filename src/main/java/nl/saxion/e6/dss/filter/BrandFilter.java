package nl.saxion.e6.dss.filter;

import nl.saxion.e6.dss.domain.BrandCategory;

public class BrandFilter extends BaseFilter {

    private BrandCategory brandCategory;

    public BrandFilter() {
    }

    public BrandFilter(String sortDir) {
        super(SortDirection.valueOf(sortDir, SortDirection.ASC));
    }

    public BrandFilter(SortDirection sortDir) {
        super(sortDir);
    }

    public BrandCategory getBrandCategory() {
        return brandCategory;
    }

    public void setBrandCategory(BrandCategory brandCategory) {
        this.brandCategory = brandCategory;
    }

    @Override
    public String toString() {
        var builder = new StringBuilder();
        if (brandCategory != null) {
            builder.append("bc=");
            builder.append(brandCategory);
            builder.append(" ");
        }
        builder.append(super.toString());
        return builder.toString();
    }

}
