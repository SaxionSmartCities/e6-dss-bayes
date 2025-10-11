package nl.saxion.e6.dss.web.converter;

import jakarta.faces.application.FacesMessage;
import jakarta.faces.component.UIComponent;
import jakarta.faces.context.FacesContext;
import jakarta.faces.convert.Converter;
import jakarta.faces.convert.ConverterException;
import jakarta.faces.convert.FacesConverter;
import jakarta.inject.Inject;
import nl.saxion.e6.dss.domain.DeviceType;
import nl.saxion.e6.dss.service.DeviceService;
import org.apache.commons.lang3.math.NumberUtils;
import org.slf4j.Logger;


/**
 * Converter class for a DeviceType. It uses an EJB for the actual conversion, with help of OmniFaces.
 * IMPORTANT: Model object must implement equals()!!!!
 *
 * @author Jaap Reitsma
 *
 */
@FacesConverter(value = "deviceTypeConverter")
public class DeviceTypeConverter implements Converter<DeviceType> {
    @Inject
    private Logger logger;

    @Inject
    private DeviceService deviceService;

    @Override
    public DeviceType getAsObject(FacesContext context, UIComponent component, String value) {
        DeviceType dc = null;
        if (value != null && !value.isEmpty()) {
            if (NumberUtils.isCreatable(value)) {
                dc = deviceService.findDeviceType(Long.parseLong(value)).orElse(null);
            }
        }
        if (dc == null) {
            throw new ConverterException(
                    new FacesMessage("Invalid device type"));
        }
        if (logger.isTraceEnabled()) {
            logger.trace("AsObject DeviceType {} --> {}", value, dc);
        }
        return dc;
    }

    @Override
    public String getAsString(FacesContext context, UIComponent component, DeviceType modelValue) {
        String value = null;
        if (modelValue != null) {
            value = modelValue.getId().toString();
            if (logger.isTraceEnabled()) {
                logger.trace("AsString DeviceType {} --> {}}", modelValue.getId(), value);
            }
        }
        return value;
    }
}
