package nl.saxion.e6.dss.filter;

import java.time.OffsetDateTime;


public class UserFilter extends PeriodFilter {

    public UserFilter() {
    }

    public UserFilter(String sortDir) {
        super(SortDirection.valueOf(sortDir, SortDirection.DESC));
    }

    public UserFilter(OffsetDateTime since, OffsetDateTime until, String sortDir) {
        this(sortDir);
        setSince(since);
        setUntil(until);
    }

}
