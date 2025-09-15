package nl.saxion.e6.dss.web;

import jakarta.annotation.PostConstruct;
import jakarta.enterprise.context.SessionScoped;
import jakarta.faces.context.FacesContext;
import jakarta.inject.Named;
import jakarta.servlet.http.HttpSession;

import java.io.Serial;
import java.io.Serializable;
import java.util.Locale;

@Named("localeBacking")
@SessionScoped
public class LocaleBacking implements Serializable {
    @Serial
    private static final long serialVersionUID = 4930940291624393202L;
    private Locale locale;

    public LocaleBacking() {
    }

    @PostConstruct
    public void init() {
        locale = FacesContext.getCurrentInstance().getExternalContext().getRequestLocale();
    }

    public Locale getLocale() {
        return locale;
    }

    public String getLanguage() {
        return locale.getLanguage();
    }

    public void setLanguage(String languageKey) {
        locale = new Locale.Builder().setLanguage(languageKey).build();
        FacesContext.getCurrentInstance().getViewRoot().setLocale(locale);
        /**
         * The f:view does not seem to remember the locale saved in the session. It prefers to use the browser's setting.
         * Save the locale to be used by our LocaleViewHandler.
         */
        HttpSession session = (HttpSession) FacesContext.getCurrentInstance().getExternalContext().getSession(true);
        session.setAttribute("nl.saxion.e6.dss.locale", locale);
    }
}
