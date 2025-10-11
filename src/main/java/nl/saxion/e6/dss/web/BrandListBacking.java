package nl.saxion.e6.dss.web;

import jakarta.faces.model.SelectItem;
import jakarta.faces.view.ViewScoped;
import jakarta.inject.Inject;
import jakarta.inject.Named;
import nl.saxion.e6.dss.domain.Brand;
import nl.saxion.e6.dss.domain.BrandCategory;
import nl.saxion.e6.dss.filter.BrandFilter;
import nl.saxion.e6.dss.filter.Cursor;
import nl.saxion.e6.dss.filter.SortDirection;
import nl.saxion.e6.dss.service.DeviceService;
import nl.saxion.e6.dss.web.common.BackingBean;
import nl.saxion.e6.dss.web.util.FacesUtils;
import org.slf4j.Logger;

import java.io.Serial;
import java.io.Serializable;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;


/**
 * Backing bean for global settings
 *
 * @author Jaap Reitsma
 *
 */
@Named
@ViewScoped
//@Logging
public class BrandListBacking extends BackingBean implements Serializable {
    @Serial
    private static final long serialVersionUID = -6705948150814709606L;

    @Inject
    private Logger logger;

    @Inject
    private DeviceService deviceService;

    private final List<SelectItem> brandCategories = new ArrayList<>();
    private final List<Brand> brands = new ArrayList<>();

    public BrandListBacking() {
        Arrays.stream(BrandCategory.values()).forEach((bc) ->
                brandCategories.add(new SelectItem(bc, FacesUtils.findLabel("msg", bc.name())))
        );
    }

    public List<Brand> getBrands() {
        if (brands.isEmpty()) {
            var filter = new BrandFilter(SortDirection.ASC);
            var cursor = new Cursor(1000, 0);
            brands.addAll(deviceService.getBrands(Brand.DEFAULT_GRAPH, filter, cursor).getData());
        }
        return brands;
    }

    public List<SelectItem> getBrandCategories() {
        return brandCategories;
    }
}