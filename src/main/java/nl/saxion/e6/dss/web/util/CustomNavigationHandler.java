package nl.saxion.e6.dss.web.util;

import jakarta.faces.application.ConfigurableNavigationHandler;
import jakarta.faces.application.ConfigurableNavigationHandlerWrapper;
import jakarta.faces.context.FacesContext;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class CustomNavigationHandler extends ConfigurableNavigationHandlerWrapper {
    private static final Logger logger = LoggerFactory.getLogger(CustomNavigationHandler.class);

    public CustomNavigationHandler(ConfigurableNavigationHandler wrapped) {
        super(wrapped);
    }

    @Override
    public void handleNavigation(FacesContext context, String from, String outcome) {
        logger.debug("Navigate from {} --> {}", from, outcome);
        getWrapped().handleNavigation(context, from, outcome);
    }

    @Override
    public void performNavigation(String outcome) {
        logger.debug("Navigate to {}", outcome);
        getWrapped().performNavigation(outcome);
    }

}