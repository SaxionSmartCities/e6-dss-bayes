package nl.saxion.e6.dss.web.converter;

import jakarta.faces.component.UIComponent;
import jakarta.faces.context.FacesContext;
import jakarta.faces.convert.Converter;
import jakarta.faces.convert.FacesConverter;
import jakarta.inject.Inject;
import nl.saxion.e6.dss.domain.BrandCategory;
import nl.saxion.e6.dss.service.DeviceService;
import org.slf4j.Logger;


/**
 * Converter class for a theme. It uses an EJB for the actual conversion, with help of OmniFaces.
 * IMPORTANT: Model object must implement equals()!!!!
 *
 * @author Jaap Reitsma
 *
 */
@FacesConverter(value = "brandCategoryConverter")
public class BrandCategoryConverter implements Converter<BrandCategory> {
    @Inject
    private Logger logger;

    @Inject
    private DeviceService deviceService;

    @Override
    public BrandCategory getAsObject(FacesContext context, UIComponent component, String value) {
        BrandCategory b = null;
        if (value != null && !value.isEmpty()) {
            b = deviceService.findBrandCategory(value);
        }
        if (logger.isDebugEnabled()) {
            logger.debug("AsObject BrandCategory {} --> {}", value, b);
        }
        return b;
    }

    @Override
    public String getAsString(FacesContext context, UIComponent component, BrandCategory modelValue) {
        String value = null;
        if (modelValue != null) {
            value = modelValue.getId();
            if (logger.isDebugEnabled()) {
                logger.debug("AsString BrandCategory {} --> {}}", modelValue.getId(), value);
            }
        }
        return value;
    }
}
