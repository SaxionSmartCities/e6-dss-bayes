package nl.saxion.e6.dss.web;

import jakarta.annotation.PostConstruct;
import jakarta.faces.model.SelectItem;
import jakarta.faces.view.ViewScoped;
import jakarta.inject.Inject;
import jakarta.inject.Named;
import nl.saxion.e6.dss.domain.Brand;
import nl.saxion.e6.dss.domain.BrandCategory;
import nl.saxion.e6.dss.service.DeviceService;
import nl.saxion.e6.dss.web.util.FacesUtils;
import org.slf4j.Logger;

import java.io.Serial;
import java.io.Serializable;
import java.util.ArrayList;
import java.util.Arrays;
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
public class BrandBacking extends BackingBean implements Serializable {
    @Serial
    private static final long serialVersionUID = 2620263036021662114L;
    @Inject
    private Logger logger;
    @Inject
    private DeviceService deviceService;

    private String brandName;
    private BrandCategory brandCategory;
    private final List<SelectItem> brandCategories = new ArrayList<>();

    public BrandBacking() {
        Arrays.stream(BrandCategory.values()).forEach((bc) ->
                brandCategories.add(new SelectItem(bc, FacesUtils.findLabel("msg", bc.name()))));
    }

    @PostConstruct
    public void init() {
    }

    public List<SelectItem> getBrandCategories() {
        return brandCategories;
    }

    public String getBrandName() {
        return brandName;
    }

    public void setBrandName(String brandName) {
        this.brandName = brandName;
    }

    public BrandCategory getBrandCategory() {
        return brandCategory;
    }

    public void setBrandCategory(BrandCategory brandCategory) {
        this.brandCategory = brandCategory;
    }

    public void saveBrand() {
        try {
            Brand b = new Brand();
            b.setDisplayName(brandName);
            b.setBrandCategory(brandCategory);
            b.setId(brandName.toLowerCase().replaceAll("\\s", ""));
            deviceService.saveBrand(b);
        } catch (Exception e) {
            FacesUtils.addError("Error saving account", e, logger);
        }
    }
}