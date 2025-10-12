package nl.saxion.e6.dss.web;

import jakarta.faces.view.ViewScoped;
import jakarta.inject.Inject;
import jakarta.inject.Named;
import nl.saxion.e6.dss.domain.DeviceType;
import nl.saxion.e6.dss.filter.Cursor;
import nl.saxion.e6.dss.filter.DeviceTypeFilter;
import nl.saxion.e6.dss.filter.SortDirection;
import nl.saxion.e6.dss.service.DeviceService;
import nl.saxion.e6.dss.web.common.BackingBean;
import org.slf4j.Logger;

import java.io.Serial;
import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;


/**
 * Backing bean for device type list.
 *
 * @author Jaap Reitsma
 *
 */
@Named
@ViewScoped
//@Logging
public class DeviceTypeListBacking extends BackingBean implements Serializable {
    @Serial
    private static final long serialVersionUID = -6705948150814709606L;

    @Inject
    private Logger logger;

    @Inject
    private DeviceService deviceService;

    private final List<DeviceType> deviceTypes = new ArrayList<>();
    private final List<String> eu6Categories = new ArrayList<>();
    private final List<String> eu10Categories = new ArrayList<>();

    public DeviceTypeListBacking() {
    }

    public List<DeviceType> getDeviceTypes() {
        if (deviceTypes.isEmpty()) {
            var filter = new DeviceTypeFilter(SortDirection.ASC);
            var cursor = new Cursor(1000, 0);
            deviceTypes.addAll(deviceService.getDeviceTypes(DeviceType.DEVICE_CATEGORY, filter, cursor).getData());

            Set<String> eu6set = deviceTypes.stream().map(dt -> dt.getDeviceCategory().getCategoryEu6())
                    .collect(Collectors.toSet());
            eu6Categories.addAll(eu6set);
            eu6Categories.sort(String::compareTo);

            Set<String> eu10set = deviceTypes.stream().map(dt -> dt.getDeviceCategory().getCategoryEu10())
                    .collect(Collectors.toSet());
            eu10Categories.addAll(eu10set);
            eu10Categories.sort(String::compareTo);
        }
        return deviceTypes;
    }

    public List<String> getEu6Categories() {
        return eu6Categories;
    }
    
    public List<String> getEu10Categories() {
        return eu10Categories;
    }
}