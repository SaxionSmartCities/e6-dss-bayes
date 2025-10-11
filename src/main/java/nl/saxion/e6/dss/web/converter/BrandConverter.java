package nl.saxion.e6.dss.web.converter;

import jakarta.faces.application.FacesMessage;
import jakarta.faces.component.UIComponent;
import jakarta.faces.context.FacesContext;
import jakarta.faces.convert.Converter;
import jakarta.faces.convert.ConverterException;
import jakarta.faces.convert.FacesConverter;
import jakarta.inject.Inject;
import nl.saxion.e6.dss.domain.Brand;
import nl.saxion.e6.dss.service.DeviceService;
import org.apache.commons.lang3.math.NumberUtils;
import org.slf4j.Logger;


/**
 * Converter class for a Brand. It uses an EJB for the actual conversion, with help of OmniFaces.
 * IMPORTANT: Model object must implement equals()!!!!
 *
 * @author Jaap Reitsma
 *
 */
@FacesConverter(value = "brandConverter")
public class BrandConverter implements Converter<Brand> {
    @Inject
    private Logger logger;

    @Inject
    private DeviceService deviceService;

    @Override
    public Brand getAsObject(FacesContext context, UIComponent component, String value) {
        Brand b = null;
        if (value != null && !value.isEmpty()) {
            if (NumberUtils.isCreatable(value)) {
                b = deviceService.findBrand(Long.parseLong(value)).orElse(null);
            }
        }
        if (b == null) {
            throw new ConverterException(
                    new FacesMessage("Invalid brand name"));
        }
        if (logger.isTraceEnabled()) {
            logger.trace("AsObject Brand {} --> {}", value, b);
        }
        return b;
    }

    @Override
    public String getAsString(FacesContext context, UIComponent component, Brand modelValue) {
        String value = null;
        if (modelValue != null) {
            value = modelValue.getId().toString();
            if (logger.isTraceEnabled()) {
                logger.trace("AsString Brand {} --> {}}", modelValue.getId(), value);
            }
        }
        return value;
    }
}
