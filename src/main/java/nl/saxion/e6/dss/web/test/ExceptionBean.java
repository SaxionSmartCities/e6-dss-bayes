package nl.saxion.e6.dss.web.test;

import jakarta.enterprise.context.RequestScoped;
import jakarta.inject.Named;
import org.omnifaces.util.Faces;

@Named
@RequestScoped
public class ExceptionBean {

    public void throwRuntimeException() {
        throw new RuntimeException("peek-a-boo");
    }

    public void throwTestException() throws TestException {
        throw new TestException("DB fail somehow");
    }

    public void throwEpicFailException() throws EpicFailException {
        throw new EpicFailException();
    }

    public String expireSessionNow() {
        Faces.getSession().setMaxInactiveInterval(1);
        return null;
    }
}
