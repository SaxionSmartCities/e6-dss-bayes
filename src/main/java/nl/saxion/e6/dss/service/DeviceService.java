package nl.saxion.e6.dss.service;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.persistence.NoResultException;
import jakarta.transaction.Transactional;
import jakarta.validation.ConstraintViolationException;
import jakarta.validation.Validator;
import nl.saxion.e6.dss.domain.*;
import nl.saxion.e6.dss.filter.*;
import nl.saxion.e6.dss.repository.*;
import org.slf4j.Logger;

import java.io.Serial;
import java.io.Serializable;
import java.util.List;
import java.util.Optional;


/**
 * Application-scoped service for the management of the Devices.
 * <p>
 * TODO: Security
 *
 * @author Jaap Reitsma
 *
 */

@ApplicationScoped
@Transactional
//@Logging
public class DeviceService implements Serializable {
    @Serial
    private static final long serialVersionUID = -3160993096687246228L;
    public static final Integer MAX_RESULTS = 1000;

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
    private BrandCategoryModelDao brandCategoryModelDao;

    @Inject
    private BrandDao brandDao;

    @Inject
    private ModelParameterSetDao modelParameterSetDao;

    @Inject
    private DeviceTypeDao deviceTypeDao;

    @Inject
    private DeviceDao deviceDao;

    @Inject
    private DeviceAnalysisDao deviceAnalysisDao;

    @Inject
    private ModelVersionDao modelVersionDao;

    @Inject
    private DailySequenceDao dailySequenceDao;

    public void addDeviceTrackerId(Device device) {
        if (device.getTrackerId() == null) {
            device.setTrackerId(dailySequenceDao.nextValue());
        }
    }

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
        PagedResult<Long> ids = deviceCategoryDao.listCountedCategories(filter, cursor);
        List<DeviceCategory> results = null;
        if (ids.getTotalCount() > 0) {
            // Get the actual data
            results = deviceCategoryDao.loadGraphs(ids.getData(), graphName, DeviceCategory::getId);
        }
        return new PagedResult<>(results, cursor, ids.getTotalCount());
    }

    public Optional<Brand> findBrand(Long id) {
        return brandDao.loadGraph(id, Brand.DEFAULT_GRAPH);
    }

    public List<Brand> searchBrand(String contains) {
        return brandDao.searchBrandByDisplayName(contains);
    }


    public void saveBrand(Brand brand) {
        brand.setName(brand.getDisplayName().toLowerCase().replaceAll("\\s", ""));
        brandDao.save(brand);
    }

    public BrandCategoryModel findLatestByBrandCategory(BrandCategory category) {
        return brandCategoryModelDao.findLatestByBrandCategory(category);
    }

    public BrandCategoryModel findModelByBrandCategoryAndVersion(BrandCategory category, ModelVersion version) {
        return brandCategoryModelDao.findByBrandCategoryAndVersion(category, version)
                .orElseThrow(() -> new IllegalStateException(String.format("No brand category model found for category %s and version %s", category.name(), version.getId()))
                );
    }

    public DeviceCategoryModel findLatestModelByDeviceCategory(DeviceCategory category) {
        return deviceCategoryModelDao.findLatestByDeviceCategory(category);
    }

    public DeviceCategoryModel findModelByDeviceCategoryAndVersion(DeviceCategory category, ModelVersion version) {
        return deviceCategoryModelDao.findByDeviceCategoryAndVersion(category, version)
                .orElseThrow(() -> new IllegalStateException(String.format("No device category model found for category %s and version %s", category.getId(), version.getId()))
                );
    }

    public List<DeviceCategoryModel> listLatestDeviceCategoryModels() {
        return deviceCategoryModelDao.listLatest();
    }

    public ModelParameterSet findLatestModelParameterSet() {
        return modelParameterSetDao.findLatest();
    }

    public ModelParameterSet findModelParameterSetByVersion(ModelVersion version) {
        return modelParameterSetDao.findByVersion(version)
                .orElseThrow(() -> new IllegalStateException(String.format("No model parameter set found for version %s", version.getId()))
                );
    }

    public ModelVersion findLatestModelVersion() {
        return modelVersionDao.findLatest();
    }

    public Optional<DeviceType> findDeviceType(Long id) {
        return deviceTypeDao.loadGraph(id, DeviceType.DEFAULT_GRAPH);
    }

    public List<DeviceType> searchDeviceType(String contains) {
        return deviceTypeDao.searchDeviceTypeByDisplayName(contains);
    }

    public Optional<Device> findDevice(Long id, String graphName) {
        return deviceDao.loadGraph(id, graphName);
    }

    public void saveDevice(Device device, DeviceAnalysis firstAnalysis) {
        var mv = modelVersionDao.findLatest();
        firstAnalysis.setModelVersion(mv);
        firstAnalysis.setDevice(device);
        if (device.getId() == null) {
            deviceDao.save(device);
        } else {
            deviceDao.merge(device);
        }
        if (firstAnalysis.getId() == null) {
            deviceAnalysisDao.save(firstAnalysis);
        } else {
            deviceAnalysisDao.merge(firstAnalysis);
        }
        // Mark the images as non-temporary
        var title = String.format("%s %s %s", device.getTrackerId(), device.getBrand().getName(), device.getModelType() != null ? device.getModelType() : "");
        var files = deviceDao.findImagesByDevice(device);
        files.forEach(f -> {
            f.setTempFile(false);
            f.setTitle(title);
        });
    }

    public PagedResult<Brand> getBrands(String graphName, BrandFilter filter, Cursor cursor) {
        cursor.validate(MAX_RESULTS, 0);
        var constraintViolations = validator.validate(filter);
        if (!constraintViolations.isEmpty()) {
            throw new ConstraintViolationException(constraintViolations);
        }
        PagedResult<Long> ids = brandDao.listCountedBrands(filter, cursor);
        List<Brand> results = null;
        if (ids.getTotalCount() > 0) {
            // Get the actual data
            results = brandDao.loadGraphs(ids.getData(), graphName, Brand::getId);
        }
        return new PagedResult<>(results, cursor, ids.getTotalCount());
    }

    public PagedResult<DeviceType> getDeviceTypes(String graphName, DeviceTypeFilter filter, Cursor cursor) {
        cursor.validate(MAX_RESULTS, 0);
        var constraintViolations = validator.validate(filter);
        if (!constraintViolations.isEmpty()) {
            throw new ConstraintViolationException(constraintViolations);
        }
        PagedResult<Long> ids = deviceTypeDao.listCountedDeviceTypes(filter, cursor);
        List<DeviceType> results = null;
        if (ids.getTotalCount() > 0) {
            // Get the actual data
            results = deviceTypeDao.loadGraphs(ids.getData(), graphName, DeviceType::getId);
        }
        return new PagedResult<>(results, cursor, ids.getTotalCount());
    }

    public PagedResult<Device> listDevices(String graphName, DeviceFilter filter, Cursor cursor) {
        cursor.validate(1000, 0);
        var constraintViolations = validator.validate(filter);
        if (!constraintViolations.isEmpty()) {
            throw new ConstraintViolationException(constraintViolations);
        }
        PagedResult<Long> ids = deviceDao.listCountedDevices(filter, cursor);
        List<Device> results = null;
        if (ids.getTotalCount() > 0) {
            // Get the actual data
            results = deviceDao.loadGraphs(ids.getData(), graphName, Device::getId);
        }
        return new PagedResult<>(results, cursor, ids.getTotalCount());
    }

    public PagedResult<DeviceAnalysis> listDeviceAnalysisRecords(String graphName, DeviceAnalysisFilter filter, Cursor cursor) {
        cursor.validate(10000, 0);
        var constraintViolations = validator.validate(filter);
        if (!constraintViolations.isEmpty()) {
            throw new ConstraintViolationException(constraintViolations);
        }
        if (filter.isLatestVersion()) {
            filter.setVersion(modelVersionDao.findLatest());
        }
        PagedResult<Long> ids = deviceAnalysisDao.listCountedDeviceAnalysis(filter, cursor);
        List<DeviceAnalysis> results = null;
        if (ids.getTotalCount() > 0) {
            // Get the actual data
            results = deviceAnalysisDao.loadGraphs(ids.getData(), graphName, DeviceAnalysis::getId);
        }
        return new PagedResult<>(results, cursor, ids.getTotalCount());
    }

    public List<ModelVersion> listModelVersionsByDevice(Device device) {
        return deviceAnalysisDao.findModelVersionsByDevice(device);
    }

    public DeviceAnalysis findDeviceAnalysisByDeviceAndVersion(Device device, ModelVersion version) {
        return deviceAnalysisDao.findByDeviceAndModelVersion(device, version)
                .orElseThrow(() -> new IllegalArgumentException(
                        String.format("No analysis exists for device %d and model version %d",
                                device.getId(), version.getId())));
    }

}
