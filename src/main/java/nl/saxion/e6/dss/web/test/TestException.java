package nl.saxion.e6.dss.web.test;

import java.io.Serial;
import java.sql.SQLException;

public class TestException extends SQLException {
    @Serial
    private static final long serialVersionUID = 1L;

    public TestException(String reason) {
        super(reason);
    }
}
