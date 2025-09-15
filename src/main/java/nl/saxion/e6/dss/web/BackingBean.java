package nl.saxion.e6.dss.web;

import jakarta.faces.context.FacesContext;
import jakarta.inject.Inject;
import nl.saxion.e6.dss.web.util.FacesUtils;
import org.omnifaces.util.Faces;
import org.omnifaces.util.Messages;
import org.primefaces.PrimeFaces;
import org.slf4j.Logger;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.List;

/**
 * Basic backing bean, intended as super class for all backing beans.
 *
 * @author Jaap Reitsma
 *
 */
public class BackingBean {
    @Inject
    private Logger logger;

    public BackingBean() {
        if (logger.isDebugEnabled()) {
            FacesContext context = FacesContext.getCurrentInstance();
            String viewId = context.getViewRoot().getViewId();
            logger.debug(String.format("viewId = %s", viewId));
        }
    }

    public boolean isFormMessageBufferEmpty(String clientIdPrefix) {
        return FacesUtils.isMessageBufferEmpty(clientIdPrefix);
    }

    public boolean isMessageBufferEmpty() {
        boolean isEmpty = Messages.isEmpty();
//		logger.debug(String.format("Global message buffer empty? %s", String.valueOf(isEmpty)));
        return isEmpty;
    }

    public boolean isMessageBufferEmpty(String clientId) {
        return Messages.isEmpty(clientId);
    }

    public boolean isAdmin() {
        return Faces.getRequest().isUserInRole("ADMIN");
    }

    public void clearMultiViewState() {
        FacesContext context = FacesContext.getCurrentInstance();
        String viewId = context.getViewRoot().getViewId();
        PrimeFaces.current().multiViewState().clearAll(viewId, true, this::showMessage);
    }

    private void showMessage(String clientId) {
        Messages.addInfo(null, Faces.getResourceBundle("msg").getString("info_table_state_cleared"));
    }

    protected List<String> createdSortedList(Collection<String> cs) {
        List<String> list = new ArrayList<String>(cs);
        Collections.sort(list);
        return list;
    }

}
