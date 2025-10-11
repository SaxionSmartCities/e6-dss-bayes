package nl.saxion.e6.dss.web.converter;

import jakarta.faces.component.UIComponent;
import jakarta.faces.context.FacesContext;
import jakarta.faces.convert.Converter;
import jakarta.faces.convert.FacesConverter;
import jakarta.inject.Inject;
import nl.saxion.e6.dss.domain.DeviceCategory;
import nl.saxion.e6.dss.service.DeviceService;
import org.apache.commons.lang3.math.NumberUtils;
import org.slf4j.Logger;


/**
 * Converter class for a DeviceCategory. It uses an EJB for the actual conversion, with help of OmniFaces.
 * IMPORTANT: Model object must implement equals()!!!!
 *
 * @author Jaap Reitsma
 *
 */
@FacesConverter(value = "deviceCategoryConverter")
public class DeviceCategoryConverter implements Converter<DeviceCategory> {
    @Inject
    private Logger logger;

    @Inject
    private DeviceService deviceService;

    @Override
    public DeviceCategory getAsObject(FacesContext context, UIComponent component, String value) {
        DeviceCategory dc = null;
        if (value != null && !value.isEmpty()) {
            if (NumberUtils.isCreatable(value)) {
                dc = deviceService.findDeviceCategory(Long.parseLong(value));
            }
        }
        if (logger.isTraceEnabled()) {
            logger.trace("AsObject DeviceCategory {} --> {}", value, dc);
        }
        return dc;
    }

    @Override
    public String getAsString(FacesContext context, UIComponent component, DeviceCategory modelValue) {
        String value = null;
        if (modelValue != null) {
            value = modelValue.getId().toString();
            if (logger.isTraceEnabled()) {
                logger.trace("AsString DeviceCategory {} --> {}}", modelValue.getId(), value);
            }
        }
        return value;
    }
}
