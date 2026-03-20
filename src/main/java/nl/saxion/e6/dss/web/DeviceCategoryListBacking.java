package nl.saxion.e6.dss.web;

import jakarta.faces.view.ViewScoped;
import jakarta.inject.Inject;
import jakarta.inject.Named;
import nl.saxion.e6.dss.domain.DeviceCategory;
import nl.saxion.e6.dss.domain.DeviceCategoryModel;
import nl.saxion.e6.dss.filter.Cursor;
import nl.saxion.e6.dss.filter.DeviceCategoryFilter;
import nl.saxion.e6.dss.filter.SortDirection;
import nl.saxion.e6.dss.service.DeviceService;
import nl.saxion.e6.dss.web.common.BackingBean;
import org.slf4j.Logger;

import java.io.Serial;
import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Function;
import java.util.stream.Collectors;


/**
 * Backing bean for device category list.
 *
 * @author Jaap Reitsma
 *
 */
@Named
@ViewScoped
//@Logging
public class DeviceCategoryListBacking extends BackingBean implements Serializable {
    @Serial
    private static final long serialVersionUID = -6705948150814709606L;

    @Inject
    private Logger logger;

    @Inject
    private DeviceService deviceService;

    public static class Report {
        private final DeviceCategory category;
        private final DeviceCategoryModel model;

        public Report(DeviceCategory aCategory, DeviceCategoryModel aModel) {
            this.category = aCategory;
            this.model = aModel;
        }

        public DeviceCategory getCategory() {
            return category;
        }

        public DeviceCategoryModel getModel() {
            return model;
        }
    }

    private final List<Report> categories = new ArrayList<>();

    public DeviceCategoryListBacking() {
    }

    public List<Report> getCategories() {
        if (categories.isEmpty()) {
            var filter = new DeviceCategoryFilter(SortDirection.ASC);
            filter.setStandardOnly(false);
            var cursor = new Cursor();
            var cats = deviceService.getDeviceCategories(null, filter, cursor).getData();
            var mods = deviceService.listLatestDeviceCategoryModels().stream().collect(Collectors.toMap(DeviceCategoryModel::getId, Function.identity()));
            var rep = cats.stream().map(cat -> new Report(cat, mods.get(cat.getId()))).toList();
            categories.addAll(rep);
        }
        return categories;
    }

}