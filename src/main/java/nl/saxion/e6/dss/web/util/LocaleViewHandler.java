package nl.saxion.e6.dss.web.util;

import jakarta.faces.application.ViewHandler;
import jakarta.faces.application.ViewHandlerWrapper;
import jakarta.faces.context.FacesContext;
import jakarta.servlet.http.HttpSession;

import java.util.Locale;

/**
 * The f:view locale seems to be forgotten by JSF, instead the browsers preference is taken. I could not find
 * the cause. Now use this view handler to retrieve/calculate the proper locale.
 */
public class LocaleViewHandler extends ViewHandlerWrapper {

    public LocaleViewHandler(ViewHandler wrapped) {
        super(wrapped);
    }

    public Locale calculateLocale(FacesContext context) {
        HttpSession session = (HttpSession) context.getExternalContext().getSession(false);
        if (session != null) {
//            Enumeration<String> names = session.getAttributeNames();
            //Return the locale saved by the managed bean earlier
            Locale locale = (Locale) session.getAttribute("nl.saxion.e6.dss.locale");
            if (locale != null) {
                return locale;
            }
        }
        return super.calculateLocale(context);
    }
}