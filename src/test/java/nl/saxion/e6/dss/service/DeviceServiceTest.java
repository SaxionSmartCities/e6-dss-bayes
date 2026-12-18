package nl.saxion.e6.dss.service;

import jakarta.persistence.NoResultException;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.ConstraintViolationException;
import jakarta.validation.Validator;
import nl.saxion.e6.dss.domain.Brand;
import nl.saxion.e6.dss.domain.BrandCategory;
import nl.saxion.e6.dss.domain.Device;
import nl.saxion.e6.dss.domain.DeviceAnalysis;
import nl.saxion.e6.dss.domain.DeviceCategory;
import nl.saxion.e6.dss.domain.DeviceCategoryModel;
import nl.saxion.e6.dss.domain.FileDescriptor;
import nl.saxion.e6.dss.domain.ModelParameterSet;
import nl.saxion.e6.dss.domain.ModelVersion;
import nl.saxion.e6.dss.filter.Cursor;
import nl.saxion.e6.dss.filter.DeviceCategoryFilter;
import nl.saxion.e6.dss.repository.BrandCategoryModelDao;
import nl.saxion.e6.dss.repository.BrandDao;
import nl.saxion.e6.dss.repository.DailySequenceDao;
import nl.saxion.e6.dss.repository.DeviceAnalysisDao;
import nl.saxion.e6.dss.repository.DeviceCategoryDao;
import nl.saxion.e6.dss.repository.DeviceCategoryModelDao;
import nl.saxion.e6.dss.repository.DeviceDao;
import nl.saxion.e6.dss.repository.DeviceTypeDao;
import nl.saxion.e6.dss.repository.ModelParameterSetDao;
import nl.saxion.e6.dss.repository.ModelVersionDao;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.slf4j.Logger;

import java.util.Collections;
import java.util.List;
import java.util.Optional;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class DeviceServiceTest {

    @Mock
    private Logger log;

    @Mock
    private Validator validator;

    @Mock
    private DeviceCategoryDao deviceCategoryDao;

    @Mock
    private DeviceCategoryModelDao deviceCategoryModelDao;

    @Mock
    private BrandCategoryModelDao brandCategoryModelDao;

    @Mock
    private BrandDao brandDao;

    @Mock
    private ModelParameterSetDao modelParameterSetDao;

    @Mock
    private DeviceTypeDao deviceTypeDao;

    @Mock
    private DeviceDao deviceDao;

    @Mock
    private DeviceAnalysisDao deviceAnalysisDao;

    @Mock
    private ModelVersionDao modelVersionDao;

    @Mock
    private DailySequenceDao dailySequenceDao;

    @InjectMocks
    private DeviceService deviceService;

    @Test
    @DisplayName("addDeviceTrackerId should set next value when trackerId is null")
    void testAddDeviceTrackerId_NullTrackerId() {
        Device device = new Device();
        when(dailySequenceDao.nextValue()).thenReturn("TRK-2026-0001");

        deviceService.addDeviceTrackerId(device);

        assertEquals("TRK-2026-0001", device.getTrackerId());
        verify(dailySequenceDao).nextValue();
    }

    @Test
    @DisplayName("addDeviceTrackerId should not overwrite existing trackerId")
    void testAddDeviceTrackerId_ExistingTrackerId() {
        Device device = new Device();
        device.setTrackerId("TRK-EXISTING");

        deviceService.addDeviceTrackerId(device);

        assertEquals("TRK-EXISTING", device.getTrackerId());
        verify(dailySequenceDao, never()).nextValue();
    }

    @Test
    @DisplayName("findDeviceCategory should return category when found")
    void testFindDeviceCategory_Success() {
        DeviceCategory category = new DeviceCategory(10L);
        when(deviceCategoryDao.find(10L)).thenReturn(Optional.of(category));

        DeviceCategory result = deviceService.findDeviceCategory(10L);

        assertNotNull(result);
        assertEquals(10L, result.getId());
        verify(deviceCategoryDao).find(10L);
    }

    @Test
    @DisplayName("findDeviceCategory should throw NoResultException when not found")
    void testFindDeviceCategory_NotFound() {
        when(deviceCategoryDao.find(999L)).thenReturn(Optional.empty());

        assertThrows(NoResultException.class, () -> deviceService.findDeviceCategory(999L));
    }

    @Test
    @DisplayName("saveBrand should normalize brand name and persist")
    void testSaveBrand() {
        Brand brand = new Brand();
        brand.setDisplayName("Bosch Siemens");

        deviceService.saveBrand(brand);

        assertEquals("boschsiemens", brand.getName());
        verify(brandDao).save(brand);
    }

    @Test
    @DisplayName("saveDevice should orchestrate saving new device, analysis, and updating image titles")
    void testSaveDevice_NewDeviceAndAnalysis() {
        Device device = new Device();
        device.setTrackerId("TRK-001");
        device.setModelType("Series 8");

        Brand brand = new Brand();
        brand.setName("bosch");
        device.setBrand(brand);

        DeviceAnalysis analysis = new DeviceAnalysis();

        ModelVersion modelVersion = new ModelVersion();
        modelVersion.setId(1L);
        when(modelVersionDao.findLatest()).thenReturn(modelVersion);

        FileDescriptor image = new FileDescriptor();
        image.setTempFile(true);
        when(deviceDao.findImagesByDevice(device)).thenReturn(List.of(image));

        deviceService.saveDevice(device, analysis);

        assertSame(modelVersion, analysis.getModelVersion());
        assertSame(device, analysis.getDevice());
        verify(deviceDao).save(device);
        verify(deviceAnalysisDao).save(analysis);
        assertFalse(image.isTempFile());
        assertEquals("TRK-001 bosch Series 8", image.getTitle());
    }

    @Test
    @DisplayName("saveDevice should merge existing device and analysis")
    void testSaveDevice_ExistingDeviceAndAnalysis() {
        Device device = new Device();
        device.setId(42L);
        device.setTrackerId("TRK-042");

        Brand brand = new Brand();
        brand.setName("miele");
        device.setBrand(brand);

        DeviceAnalysis analysis = new DeviceAnalysis();
        analysis.setId(84L);

        ModelVersion modelVersion = new ModelVersion();
        modelVersion.setId(2L);
        when(modelVersionDao.findLatest()).thenReturn(modelVersion);
        when(deviceDao.findImagesByDevice(device)).thenReturn(Collections.emptyList());

        deviceService.saveDevice(device, analysis);

        verify(deviceDao).merge(device);
        verify(deviceAnalysisDao).merge(analysis);
    }

    @Test
    @DisplayName("findModelByBrandCategoryAndVersion should throw IllegalStateException when missing")
    void testFindModelByBrandCategoryAndVersion_NotFound() {
        ModelVersion version = new ModelVersion();
        version.setId(1L);

        when(brandCategoryModelDao.findByBrandCategoryAndVersion(BrandCategory.A, version))
                .thenReturn(Optional.empty());

        assertThrows(IllegalStateException.class, () ->
                deviceService.findModelByBrandCategoryAndVersion(BrandCategory.A, version));
    }

    @Test
    @DisplayName("findModelByDeviceCategoryAndVersion should throw IllegalStateException when missing")
    void testFindModelByDeviceCategoryAndVersion_NotFound() {
        DeviceCategory category = new DeviceCategory(5L);
        ModelVersion version = new ModelVersion();
        version.setId(1L);

        when(deviceCategoryModelDao.findByDeviceCategoryAndVersion(category, version))
                .thenReturn(Optional.empty());

        assertThrows(IllegalStateException.class, () ->
                deviceService.findModelByDeviceCategoryAndVersion(category, version));
    }

    @Test
    @DisplayName("findModelParameterSetByVersion should throw IllegalStateException when missing")
    void testFindModelParameterSetByVersion_NotFound() {
        ModelVersion version = new ModelVersion();
        version.setId(3L);

        when(modelParameterSetDao.findByVersion(version)).thenReturn(Optional.empty());

        assertThrows(IllegalStateException.class, () ->
                deviceService.findModelParameterSetByVersion(version));
    }

    @Test
    @DisplayName("findDeviceAnalysisByDeviceAndVersion should throw IllegalArgumentException when missing")
    void testFindDeviceAnalysisByDeviceAndVersion_NotFound() {
        Device device = new Device();
        device.setId(12L);
        ModelVersion version = new ModelVersion();
        version.setId(4L);

        when(deviceAnalysisDao.findByDeviceAndModelVersion(device, version)).thenReturn(Optional.empty());

        assertThrows(IllegalArgumentException.class, () ->
                deviceService.findDeviceAnalysisByDeviceAndVersion(device, version));
    }

    @Test
    @DisplayName("getDeviceCategories should throw ConstraintViolationException when filter is invalid")
    void testGetDeviceCategories_ValidationFailure() {
        DeviceCategoryFilter filter = new DeviceCategoryFilter();
        Cursor cursor = new Cursor();

        @SuppressWarnings("unchecked")
        ConstraintViolation<DeviceCategoryFilter> violation = mock(ConstraintViolation.class);
        when(validator.validate(filter)).thenReturn(Set.of(violation));

        assertThrows(ConstraintViolationException.class, () ->
                deviceService.getDeviceCategories("default", filter, cursor));
    }
}
