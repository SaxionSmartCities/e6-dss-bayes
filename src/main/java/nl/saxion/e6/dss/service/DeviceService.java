package nl.saxion.e6.dss.service;

import jakarta.annotation.Resource;
import jakarta.ejb.SessionContext;
import jakarta.ejb.Stateless;
import jakarta.inject.Inject;
import jakarta.persistence.NoResultException;
import jakarta.validation.ConstraintViolationException;
import jakarta.validation.Validator;
import nl.saxion.e6.dss.domain.*;
import nl.saxion.e6.dss.filter.Cursor;
import nl.saxion.e6.dss.filter.DeviceCategoryFilter;
import nl.saxion.e6.dss.filter.PagedResult;
import nl.saxion.e6.dss.repository.*;
import nl.saxion.e6.dss.utils.Logging;
import org.slf4j.Logger;

import java.util.List;


/**
 * Stateless bean for the management of the Residences.
 * <p>
 * TODO: Security
 *
 * @author Jaap Reitsma
 *
 */

@Stateless
@Logging
public class DeviceService {
    public static final Integer MAX_RESULTS = 10;

    @SuppressWarnings("unused")
    @Inject
    private Logger log;

    @Inject
    private Validator validator;

    @Inject
    private DeviceCategoryDao deviceCategoryDao;

    @Inject
    private DeviceCategoryModelDao deviceCategoryModelDao;

    @Inject
    private BrandCategoryDao brandCategoryDao;

    @Inject
    private BrandCategoryModelDao brandCategoryModelDao;

    @Inject
    private BrandDao brandDao;

    @Resource
    protected SessionContext sessionContext;

    public DeviceCategory findDeviceCategory(long id) {
        return deviceCategoryDao.find(id).orElseThrow(() -> new NoResultException("DeviceCategory: " + id));
    }

    public List<String> listEuCategories(boolean useEu10, boolean standardOnly) {
        return deviceCategoryDao.listEuCategories(useEu10, standardOnly);
    }

    public PagedResult<DeviceCategory> getDeviceCategories(String graphName, DeviceCategoryFilter filter, Cursor cursor) {
        cursor.validate(MAX_RESULTS, 0);
        var constraintViolations = validator.validate(filter);
        if (!constraintViolations.isEmpty()) {
            throw new ConstraintViolationException(constraintViolations);
        }
        // This can be done much simpeler, but I used this as an example for criteria queries and counting.
        PagedResult<Long> ids = deviceCategoryDao.listCountedCategories(filter, cursor);
        List<DeviceCategory> results = null;
        if (ids.getTotalCount() > 0) {
            // Get the actual data
            results = deviceCategoryDao.loadGraphs(ids.getData(), graphName, DeviceCategory::getId);
        }
        return new PagedResult<>(results, cursor, ids.getTotalCount());
    }

    public Brand findBrand(String name) {
        return brandDao.loadGraph(name, Brand.BRAND_AND_CATEGORY).orElseThrow(() -> new NoResultException("Brand: " + name));
    }

    public List<Brand> searchBrand(String startsWith) {
        return brandDao.searchBrandByDisplayName(startsWith);
    }

    public List<BrandCategory> listBrandCategories() {
        return brandCategoryDao.findAll();
    }

    public void saveBrand(Brand brand) {
        brandDao.save(brand);
    }

    public BrandCategory findBrandCategory(String name) {
        return brandCategoryDao.find(name).orElseThrow(() -> new NoResultException("Brand Category: " + name));
    }

    public BrandCategoryModel findLatestByBrandCategory(BrandCategory category) {
        return brandCategoryModelDao.findLatestByBrandCategory(category);
    }

    public DeviceCategoryModel findLatestByDeviceCategory(DeviceCategory category) {
        return deviceCategoryModelDao.findLatestByDeviceCategory(category);
    }
}