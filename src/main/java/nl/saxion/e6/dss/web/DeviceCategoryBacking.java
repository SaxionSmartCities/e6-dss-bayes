package nl.saxion.e6.dss.web;

import jakarta.annotation.PostConstruct;
import jakarta.faces.application.FacesMessage;
import jakarta.faces.view.ViewScoped;
import jakarta.inject.Inject;
import jakarta.inject.Named;
import nl.saxion.e6.dss.domain.Brand;
import nl.saxion.e6.dss.domain.DeviceCategory;
import nl.saxion.e6.dss.filter.Cursor;
import nl.saxion.e6.dss.filter.DeviceCategoryFilter;
import nl.saxion.e6.dss.filter.SortDirection;
import nl.saxion.e6.dss.service.DeviceService;
import nl.saxion.e6.dss.utils.Logging;
import org.primefaces.event.SelectEvent;

import java.io.Serial;
import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;


/**
 * JSF bean for the device editing
 *
 * @author Jaap Reitsma
 *
 */
@Named
@ViewScoped
@Logging
public class DeviceCategoryBacking extends BackingBean implements Serializable {
    @Serial
    private static final long serialVersionUID = 3519700713373872298L;

    @Inject
    private DeviceService deviceService;
    @Inject
    private LocaleBacking localeBacking;

    private boolean useEu10 = true;
    private boolean standardOnly = true;
    private final List<String> euCategories = new ArrayList<>();
    private String selectedEuCategoryName;
    private final List<DeviceCategory> categories = new ArrayList<>();
    private DeviceCategory selectedCategory;
    private Brand selectedBrand;
    private List<Brand> brandList = new ArrayList<>();

    public DeviceCategoryBacking() {
    }

    @PostConstruct
    public void init() {
    }

    public List<String> getEuCategories() {
        if (euCategories.isEmpty()) {
            euCategories.addAll(deviceService.listEuCategories(isUseEu10(), isStandardOnly()));
        }
        return euCategories;
    }

    public List<DeviceCategory> getCategories() {
        if (categories.isEmpty() && selectedEuCategoryName != null) {
            logger.debug("getCategories() called with selectedEu6CategoryName {}", selectedEuCategoryName);
            var filter = new DeviceCategoryFilter(SortDirection.ASC);
            if (useEu10) {
                filter.setCategoryEu10(selectedEuCategoryName);
            } else {
                filter.setCategoryEu6(selectedEuCategoryName);
            }
            filter.setStandardOnly(standardOnly);
            var cursor = new Cursor();
            categories.addAll(deviceService.getDeviceCategories(null, filter, cursor).getData());
            if (categories.size() == 1) {
                selectedCategory = categories.get(0);
            }
        }
        return categories;
    }

    public String getSelectedEuCategoryName() {
        return selectedEuCategoryName;
    }

    public void setSelectedEuCategoryName(String name) {
        this.selectedEuCategoryName = name;
        this.selectedCategory = null;
        this.categories.clear();
    }

    public DeviceCategory getSelectedCategory() {
        return selectedCategory;
    }

    public void setSelectedCategory(DeviceCategory category) {
        this.selectedCategory = category;
    }

    public boolean isUseEu10() {
        return useEu10;
    }

    public void setUseEu10(boolean useEu10) {
        this.useEu10 = useEu10;
        this.selectedEuCategoryName = null;
        this.selectedCategory = null;
        this.euCategories.clear();
        this.categories.clear();
    }

    public boolean isStandardOnly() {
        return standardOnly;
    }

    public void setStandardOnly(boolean standardOnly) {
        this.standardOnly = standardOnly;
        this.selectedEuCategoryName = null;
        this.selectedCategory = null;
        this.euCategories.clear();
        this.categories.clear();
    }

    public Brand getSelectedBrand() {
        return selectedBrand;
    }

    public void setSelectedBrand(Brand selectedBrand) {
        this.selectedBrand = selectedBrand;
    }

    public List<Brand> completeBrandList(String query) {
        this.brandList = deviceService.searchBrand(query);
        return this.brandList;
    }

    public void handleSelectBrand(SelectEvent<Brand> event) {
        Brand b = event.getObject();
        FacesMessage msg = new FacesMessage("Selected", "Item:" + b.getId());
        logger.debug("handleSelectBrand() called with {}", b.getId());
        this.selectedBrand = b;
    }
}