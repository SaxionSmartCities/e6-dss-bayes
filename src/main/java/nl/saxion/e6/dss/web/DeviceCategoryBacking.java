package nl.saxion.e6.dss.web;

import jakarta.annotation.PostConstruct;
import jakarta.faces.view.ViewScoped;
import jakarta.inject.Inject;
import jakarta.inject.Named;
import nl.saxion.e6.dss.domain.Brand;
import nl.saxion.e6.dss.domain.BrandCategoryModel;
import nl.saxion.e6.dss.domain.DeviceCategory;
import nl.saxion.e6.dss.domain.DeviceCategoryModel;
import nl.saxion.e6.dss.filter.Cursor;
import nl.saxion.e6.dss.filter.DeviceCategoryFilter;
import nl.saxion.e6.dss.filter.SortDirection;
import nl.saxion.e6.dss.service.DeviceService;
import nl.saxion.e6.dss.web.util.FacesUtils;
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
//@Logging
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
    private DeviceCategoryModel deviceCategoryModel;
    private BrandCategoryModel brandCategoryModel;
    private List<String> ageCategories = new ArrayList<>();
    private int selectedAgeCategoryIndex = -1;
    private String selectedAgeCategory = "Unknown";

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
        selectedEuCategoryName = name;
        selectedCategory = null;
        categories.clear();
    }

    public DeviceCategory getSelectedCategory() {
        return selectedCategory;
    }

    double[] E6Serie = {1.0, 1.5, 2.2, 3.3, 4.7, 6.8, 10.0, 15.0, 22.0};
    double[] E12Serie = {1.0, 1.2, 1.5, 1.8, 2.2, 2.7, 3.3, 3.9, 4.7, 5.6, 6.8, 8.2, 10.0, 12.0, 15.0, 22.0};

    public void setSelectedCategory(DeviceCategory category) {
        selectedCategory = category;
        try {
            deviceCategoryModel = deviceService.findLatestByDeviceCategory(category);
            ageCategories = createAgeCategories(deviceCategoryModel.getWeibullScale());
        } catch (Exception ex) {
            FacesUtils.addError("Error retrieving latest device category model", ex, logger);
        }
    }

    public boolean isUseEu10() {
        return useEu10;
    }

    public void setUseEu10(boolean useEu10) {
        this.useEu10 = useEu10;
        selectedEuCategoryName = null;
        selectedCategory = null;
        euCategories.clear();
        categories.clear();
    }

    public boolean isStandardOnly() {
        return standardOnly;
    }

    public void setStandardOnly(boolean standardOnly) {
        this.standardOnly = standardOnly;
        selectedEuCategoryName = null;
        selectedCategory = null;
        euCategories.clear();
        categories.clear();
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
        this.selectedBrand = event.getObject();
    }

    public DeviceCategoryModel getDeviceCategoryModel() {
        return deviceCategoryModel;
    }

    public BrandCategoryModel getBrandCategoryModel() {
        return brandCategoryModel;
    }

    private static final double[] ageSerie = {0.3, 0.7, 1.0, 1.5};

    public List<String> createAgeCategories(double scale) {
        ArrayList<String> sc = new ArrayList<>();
        int prevMax = 0;
        sc.add("Unknown");
        for (double v : ageSerie) {
            int mn = prevMax;
            int mx = Math.toIntExact(Math.round((float) v * scale));
            sc.add(String.format("%d - %d", mn, mx));
            prevMax = mx;
        }
        sc.add(String.format("%d+", prevMax));
//        for (int ix = 0; ix < sc.size(); ix++) {
//            System.out.printf("%d. %s\n", ix, sc.get(ix));
//        }
        return sc;
    }

    public List<String> getAgeCategories() {
        return ageCategories;
    }

    public String getSelectedAgeCategory() {
        return selectedAgeCategory;
    }

    public void setSelectedAgeCategory(String selectedAgeCategory) {
        this.selectedAgeCategory = selectedAgeCategory;
        logger.debug("Selected age category is: {}", selectedAgeCategory);
    }

    public int getSelectedAgeCategoryIndex() {
        return selectedAgeCategoryIndex;
    }

    public void setSelectedAgeCategoryIndex(int selectedAgeCategoryIndex) {
        this.selectedAgeCategoryIndex = selectedAgeCategoryIndex;
    }
}