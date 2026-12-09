package nl.saxion.e6.dss.resource.v1;

import jakarta.persistence.NoResultException;
import jakarta.ws.rs.WebApplicationException;
import jakarta.ws.rs.core.Response;
import nl.saxion.e6.dss.api.model.AgeCategoryType;
import nl.saxion.e6.dss.api.model.BrandCategoryType;
import nl.saxion.e6.dss.api.model.DecisionRequestType;
import nl.saxion.e6.dss.api.model.DecisionResponseType;
import nl.saxion.e6.dss.api.model.DecisionType;
import nl.saxion.e6.dss.api.model.DeviceFamilyType;
import nl.saxion.e6.dss.api.model.TechnicalConditionType;
import nl.saxion.e6.dss.api.model.TrafficLightType;
import nl.saxion.e6.dss.api.model.UsageIntensityType;
import nl.saxion.e6.dss.api.model.VisualConditionType;
import nl.saxion.e6.dss.domain.AgeCategory;
import nl.saxion.e6.dss.domain.BrandCategory;
import nl.saxion.e6.dss.domain.BrandCategoryModel;
import nl.saxion.e6.dss.domain.DeviceCategory;
import nl.saxion.e6.dss.domain.DeviceCategoryModel;
import nl.saxion.e6.dss.domain.ModelParameterSet;
import nl.saxion.e6.dss.domain.RRRDecision;
import nl.saxion.e6.dss.domain.TechnicalCondition;
import nl.saxion.e6.dss.domain.UsageIntensity;
import nl.saxion.e6.dss.domain.VisualCondition;
import nl.saxion.e6.dss.filter.Cursor;
import nl.saxion.e6.dss.filter.DeviceCategoryFilter;
import nl.saxion.e6.dss.filter.PagedResult;
import nl.saxion.e6.dss.service.BayesService;
import nl.saxion.e6.dss.service.DeviceService;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.slf4j.Logger;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.ArgumentMatchers.isNull;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
public class DeviceFamiliesResourceTest {

    @Mock
    private DeviceService deviceService;

    @Mock
    private BayesService bayesService;

    @Mock
    private Logger logger;

    @InjectMocks
    private DeviceFamiliesResource deviceFamiliesResource;

    @Test
    @DisplayName("getDeviceFamily should return 200 and mapped DeviceFamilyType when found")
    void testGetDeviceFamily_Success() {
        DeviceCategory category = new DeviceCategory(42L);
        category.setCategoryEu6("Large appliances");
        category.setCategoryEu10("Large cooling appliances");
        category.setDisplayName("Refrigerator");
        category.setExplanation("Cooling household appliance");
        category.setStandard(true);

        when(deviceService.findDeviceCategory(42L)).thenReturn(category);

        Response response = deviceFamiliesResource.getDeviceFamily(42L);

        assertNotNull(response);
        assertEquals(Response.Status.OK.getStatusCode(), response.getStatus());

        DeviceFamilyType result = (DeviceFamilyType) response.getEntity();
        assertNotNull(result);
        assertEquals(42L, result.getId());
        assertEquals("Large appliances", result.getCategoryEu6());
        assertEquals("Large cooling appliances", result.getCategoryEu10());
        assertEquals("Refrigerator", result.getDisplayName());
        assertEquals("Cooling household appliance", result.getExplanation());
        assertTrue(result.getStandard());

        verify(deviceService).findDeviceCategory(42L);
    }

    @Test
    @DisplayName("getDeviceFamily should return 404 NOT_FOUND when category does not exist")
    void testGetDeviceFamily_NotFound() {
        when(deviceService.findDeviceCategory(999L)).thenThrow(new NoResultException("Category not found"));

        Response response = deviceFamiliesResource.getDeviceFamily(999L);

        assertNotNull(response);
        assertEquals(Response.Status.NOT_FOUND.getStatusCode(), response.getStatus());
        verify(deviceService).findDeviceCategory(999L);
    }

    @Test
    @DisplayName("getDeviceFamily should return 500 INTERNAL_SERVER_ERROR on unexpected exception")
    void testGetDeviceFamily_InternalServerError() {
        when(deviceService.findDeviceCategory(anyLong())).thenThrow(new RuntimeException("Database error"));

        Response response = deviceFamiliesResource.getDeviceFamily(42L);

        assertNotNull(response);
        assertEquals(Response.Status.INTERNAL_SERVER_ERROR.getStatusCode(), response.getStatus());
        verify(deviceService).findDeviceCategory(42L);
    }

    @Test
    @DisplayName("searchDeviceFamilies should return 200 with mapped categories")
    void testSearchDeviceFamilies_Success() {
        DeviceCategory category = new DeviceCategory(10L);
        category.setCategoryEu6("Screens");
        category.setCategoryEu10("Monitors");
        category.setDisplayName("Computer Screen");
        category.setExplanation("Display unit");
        category.setStandard(false);

        PagedResult<DeviceCategory> pagedResult = new PagedResult<>(List.of(category), new Cursor(), 1L);
        when(deviceService.getDeviceCategories(isNull(), any(DeviceCategoryFilter.class), any(Cursor.class)))
                .thenReturn(pagedResult);

        Response response = deviceFamiliesResource.searchDeviceFamilies("Screens", "Monitors", false);

        assertNotNull(response);
        assertEquals(Response.Status.OK.getStatusCode(), response.getStatus());

        Object entity = response.getEntity();
        assertNotNull(entity);
        if (entity instanceof java.util.stream.Stream<?> stream) {
            List<DeviceFamilyType> results = stream.map(DeviceFamilyType.class::cast).toList();
            assertEquals(1, results.size());
            assertEquals(10L, results.get(0).getId());
            assertEquals("Computer Screen", results.get(0).getDisplayName());
        } else if (entity instanceof List<?> list) {
            assertEquals(1, list.size());
            DeviceFamilyType item = (DeviceFamilyType) list.get(0);
            assertEquals(10L, item.getId());
            assertEquals("Computer Screen", item.getDisplayName());
        }

        verify(deviceService).getDeviceCategories(isNull(), any(DeviceCategoryFilter.class), any(Cursor.class));
    }

    @Test
    @DisplayName("searchDeviceFamilies should return empty list when paged result data is null")
    void testSearchDeviceFamilies_EmptyData() {
        PagedResult<DeviceCategory> pagedResult = new PagedResult<>(null, new Cursor(), 0L);
        when(deviceService.getDeviceCategories(isNull(), any(DeviceCategoryFilter.class), any(Cursor.class)))
                .thenReturn(pagedResult);

        Response response = deviceFamiliesResource.searchDeviceFamilies(null, null, null);

        assertNotNull(response);
        assertEquals(Response.Status.OK.getStatusCode(), response.getStatus());

        Object entity = response.getEntity();
        assertNotNull(entity);
        if (entity instanceof java.util.stream.Stream<?> stream) {
            assertTrue(stream.findAny().isEmpty());
        } else if (entity instanceof List<?> list) {
            assertTrue(list.isEmpty());
        }
    }

    @Test
    @DisplayName("searchDeviceFamilies should return 500 when deviceService throws an exception")
    void testSearchDeviceFamilies_InternalServerError() {
        when(deviceService.getDeviceCategories(any(), any(), any()))
                .thenThrow(new RuntimeException("Query failure"));

        Response response = deviceFamiliesResource.searchDeviceFamilies("EU6", "EU10", true);

        assertNotNull(response);
        assertEquals(Response.Status.INTERNAL_SERVER_ERROR.getStatusCode(), response.getStatus());
    }

    @Test
    @DisplayName("estimate should compute and return DecisionResponseType with all inputs specified")
    void testEstimate_Success_AllParameters() {
        Integer deviceFamilyId = 100;

        ModelParameterSet mps = new ModelParameterSet();
        mps.setDefaultWarrantyMonths(12);
        mps.setMinSaleabilityGoodChance(0.50);
        mps.setMinSparePartsGood_Chance(0.50);
        mps.setMaxFailInWarrantyChance(0.05);
        when(deviceService.findLatestModelParameterSet()).thenReturn(mps);

        DeviceCategoryModel dcm = new DeviceCategoryModel();
        dcm.setWeibullScale(12.0);
        dcm.setWeibullShape(2.5);
        dcm.setWarrantyMonths(24);
        when(deviceService.findLatestModelByDeviceCategory(any(DeviceCategory.class))).thenReturn(dcm);

        BrandCategoryModel bcm = new BrandCategoryModel();
        bcm.setWeibullScaleFactor(1.1);
        bcm.setWeibullShapeFactor(1.0);
        when(deviceService.findLatestByBrandCategory(BrandCategory.A)).thenReturn(bcm);

        when(bayesService.getEstimatedQualityPosterior()).thenReturn(0.88);
        when(bayesService.getSaleabilityPosterior()).thenReturn(0.72);
        when(bayesService.getSparePartsQualityPosterior()).thenReturn(0.68);
        when(bayesService.getTechnicalCondition()).thenReturn(TechnicalCondition.GOOD);
        when(bayesService.getDeviceFailInWarrantyPosterior()).thenReturn(0.03);
        when(bayesService.getRealTechnicalAgeMean()).thenReturn(0.6);
        when(bayesService.getRealTechnicalAgeStdDev()).thenReturn(0.35);

        DecisionRequestType request = new DecisionRequestType();
        request.setWarrantyMonths(18);
        request.setBrandCategory(BrandCategoryType.A);
        request.setAge(4);
        request.setVisualCondition(VisualConditionType.GOOD);
        request.setUsageIntensity(UsageIntensityType.MODERATE);
        request.setQualityMargin(0.06);
        request.setFailMargin(0.03);
        request.setMinCommercialViabilityThreshold(0.60);
        request.setMinSparePartsQualityThreshold(0.55);
        request.setMaxFailInWarrantyChance(0.04);

        Response response = deviceFamiliesResource.estimate(deviceFamilyId, request);

        assertNotNull(response);
        assertEquals(Response.Status.OK.getStatusCode(), response.getStatus());

        DecisionResponseType rsp = (DecisionResponseType) response.getEntity();
        assertNotNull(rsp);
        assertEquals(DecisionType.REUSE, rsp.getDecision());
        assertEquals(0.88, rsp.getEstimatedQualityGood());
        assertEquals(0.72, rsp.getCommercialViabilityGood());
        assertEquals(TrafficLightType.GREEN, rsp.getCommercialViabilityColor());
        assertEquals(0.68, rsp.getSparePartsQualityGood());
        assertEquals(TrafficLightType.GREEN, rsp.getSparePartsQualityColor());
        assertEquals(0.03, rsp.getRiskOfEarlyFail());
        assertEquals(TrafficLightType.ORANGE, rsp.getDeviceFailInWarrantyColor());
        assertEquals(TechnicalConditionType.GOOD, rsp.getTechnicalCondition());
        assertEquals(0.6, rsp.getTechnicalAgeMean());
        assertEquals(0.35, rsp.getTechnicalAgeStdDev());
        assertEquals(12.0 * 1.1, rsp.getEconomicLifetime());
        assertEquals((1 - 0.6) * (12.0 * 1.1), rsp.getRemainingLifetime());

        verify(bayesService).setWeibull(12.0, 2.5);
        verify(bayesService).setWarrantyTime(18.0);
        verify(bayesService).setBrandReputation(BrandCategory.A);
        verify(bayesService).setDeviceWorking(true);
        verify(bayesService).setAge(4.0);
        verify(bayesService).setVisualCondition(VisualCondition.GOOD);
        verify(bayesService).setUsageIntensity(UsageIntensity.MODERATE);
        verify(bayesService).updateBeliefs();

        ArgumentCaptor<StringBuilder> requestLogCaptor = ArgumentCaptor.forClass(StringBuilder.class);
        ArgumentCaptor<StringBuilder> responseLogCaptor = ArgumentCaptor.forClass(StringBuilder.class);
        verify(logger).info(eq("Estimate: {}"), requestLogCaptor.capture());
        verify(logger).info(eq("Estimate response: {}"), responseLogCaptor.capture());

        String requestLog = requestLogCaptor.getValue().toString();
        assertTrue(requestLog.contains("unu-key: 100"));
        assertTrue(requestLog.contains("warrantyMonths: 18"));
        assertTrue(requestLog.contains("brandCategory: A"));
        assertTrue(requestLog.contains("age: 4"));
        assertTrue(requestLog.contains("visualCondition: GOOD"));
        assertTrue(requestLog.contains("usageIntensity: MODERATE"));

        String responseLog = responseLogCaptor.getValue().toString();
        assertTrue(responseLog.contains("unu-key: 100"));
        assertTrue(responseLog.contains("decision: REUSE"));
        assertTrue(responseLog.contains("earlyFail: ORANGE"));
        assertTrue(responseLog.contains("commercialViable: GREEN"));
        assertTrue(responseLog.contains("sparePartsQuality: GREEN"));
    }

    @Test
    @DisplayName("estimate should use default fallback values when request fields are omitted")
    void testEstimate_Success_DefaultParameters_AndAgeCategory() {
        Integer deviceFamilyId = 200;

        ModelParameterSet mps = new ModelParameterSet();
        mps.setDefaultWarrantyMonths(12);
        mps.setMinSaleabilityGoodChance(0.50);
        mps.setMinSparePartsGood_Chance(0.50);
        mps.setMaxFailInWarrantyChance(0.05);
        when(deviceService.findLatestModelParameterSet()).thenReturn(mps);

        DeviceCategoryModel dcm = new DeviceCategoryModel();
        dcm.setWeibullScale(8.0);
        dcm.setWeibullShape(1.8);
        dcm.setWarrantyMonths(null); // Triggers fallback to mps defaultWarrantyMonths
        when(deviceService.findLatestModelByDeviceCategory(any(DeviceCategory.class))).thenReturn(dcm);

        BrandCategoryModel bcm = new BrandCategoryModel();
        bcm.setWeibullScaleFactor(1.0);
        bcm.setWeibullShapeFactor(1.0);
        when(deviceService.findLatestByBrandCategory(BrandCategory.B)).thenReturn(bcm);

        when(bayesService.getEstimatedQualityPosterior()).thenReturn(0.55);
        when(bayesService.getSaleabilityPosterior()).thenReturn(0.48);
        when(bayesService.getSparePartsQualityPosterior()).thenReturn(0.45);
        when(bayesService.getTechnicalCondition()).thenReturn(TechnicalCondition.FAIR);
        when(bayesService.getDeviceFailInWarrantyPosterior()).thenReturn(0.08);
        when(bayesService.getRealTechnicalAgeMean()).thenReturn(1.5);
        when(bayesService.getRealTechnicalAgeStdDev()).thenReturn(0.15);

        DecisionRequestType request = new DecisionRequestType();
        // warrantyMonths is null -> falls back to dcm (null) -> mps (12)
        // brandCategory is null -> defaults to BrandCategory.B
        // age is null, ageCategory is supplied
        request.setAgeCategory(AgeCategoryType.MIDLIFE);

        Response response = deviceFamiliesResource.estimate(deviceFamilyId, request);

        assertNotNull(response);
        assertEquals(Response.Status.OK.getStatusCode(), response.getStatus());

        DecisionResponseType rsp = (DecisionResponseType) response.getEntity();
        assertNotNull(rsp);
        assertEquals(DecisionType.RECYCLE, rsp.getDecision());
        assertEquals(0.55, rsp.getEstimatedQualityGood());
        assertEquals(0.48, rsp.getCommercialViabilityGood());
        assertEquals(TrafficLightType.RED, rsp.getCommercialViabilityColor());
        assertEquals(0.45, rsp.getSparePartsQualityGood());
        assertEquals(TrafficLightType.RED, rsp.getSparePartsQualityColor());
        assertEquals(0.08, rsp.getRiskOfEarlyFail());
        assertEquals(TrafficLightType.RED, rsp.getDeviceFailInWarrantyColor());
        assertEquals(TechnicalConditionType.FAIR, rsp.getTechnicalCondition());
        assertEquals(1.5, rsp.getTechnicalAgeMean());
        assertEquals(0.15, rsp.getTechnicalAgeStdDev());
        assertEquals(8.0 * 1.0, rsp.getEconomicLifetime());
        assertEquals(0.0, rsp.getRemainingLifetime()); // mta >= 1 returns 0

        verify(bayesService).setWeibull(8.0, 1.8);
        verify(bayesService).setWarrantyTime(12.0);
        verify(bayesService).setBrandReputation(BrandCategory.B);
        verify(bayesService).setDeviceWorking(true);
        verify(bayesService).setAgeCategory(AgeCategory.MIDLIFE);
        verify(bayesService).updateBeliefs();

        ArgumentCaptor<StringBuilder> requestLogCaptor = ArgumentCaptor.forClass(StringBuilder.class);
        verify(logger).info(eq("Estimate: {}"), requestLogCaptor.capture());
        String requestLog = requestLogCaptor.getValue().toString();
        assertTrue(requestLog.contains("unu-key: 200"));
        assertTrue(requestLog.contains("ageCategory: MIDLIFE"));
    }

    @Test
    @DisplayName("estimate should return SPARE_PARTS decision and use DeviceCategoryModel warranty when request warranty is null")
    void testEstimate_Success_SparePartsDecision_DeviceCategoryWarranty() {
        Integer deviceFamilyId = 300;

        ModelParameterSet mps = new ModelParameterSet();
        mps.setDefaultWarrantyMonths(12);
        mps.setMinSaleabilityGoodChance(0.50);
        mps.setMinSparePartsGood_Chance(0.50);
        mps.setMaxFailInWarrantyChance(0.05);
        when(deviceService.findLatestModelParameterSet()).thenReturn(mps);

        DeviceCategoryModel dcm = new DeviceCategoryModel();
        dcm.setWeibullScale(10.0);
        dcm.setWeibullShape(2.0);
        dcm.setWarrantyMonths(36); // Explicit category warranty fallback
        when(deviceService.findLatestModelByDeviceCategory(any(DeviceCategory.class))).thenReturn(dcm);

        BrandCategoryModel bcm = new BrandCategoryModel();
        bcm.setWeibullScaleFactor(1.2);
        bcm.setWeibullShapeFactor(1.0);
        when(deviceService.findLatestByBrandCategory(BrandCategory.B)).thenReturn(bcm);

        when(bayesService.getEstimatedQualityPosterior()).thenReturn(0.60);
        when(bayesService.getSaleabilityPosterior()).thenReturn(0.40); // Not viable (< 0.50)
        when(bayesService.getSparePartsQualityPosterior()).thenReturn(0.70); // Harvestable (> 0.50)
        when(bayesService.getTechnicalCondition()).thenReturn(TechnicalCondition.DUBIOUS);
        when(bayesService.getDeviceFailInWarrantyPosterior()).thenReturn(0.01); // Safe failure risk
        when(bayesService.getRealTechnicalAgeMean()).thenReturn(0.5);
        when(bayesService.getRealTechnicalAgeStdDev()).thenReturn(0.10);

        DecisionRequestType request = new DecisionRequestType();

        Response response = deviceFamiliesResource.estimate(deviceFamilyId, request);

        assertNotNull(response);
        assertEquals(Response.Status.OK.getStatusCode(), response.getStatus());

        DecisionResponseType rsp = (DecisionResponseType) response.getEntity();
        assertNotNull(rsp);
        assertEquals(DecisionType.SPARE_PARTS, rsp.getDecision());
        assertEquals(0.60, rsp.getEstimatedQualityGood());
        assertEquals(0.40, rsp.getCommercialViabilityGood());
        assertEquals(TrafficLightType.RED, rsp.getCommercialViabilityColor());
        assertEquals(0.70, rsp.getSparePartsQualityGood());
        assertEquals(TrafficLightType.GREEN, rsp.getSparePartsQualityColor());
        assertEquals(0.01, rsp.getRiskOfEarlyFail());
        assertEquals(TrafficLightType.GREEN, rsp.getDeviceFailInWarrantyColor());
        assertEquals(TechnicalConditionType.DUBIOUS, rsp.getTechnicalCondition());
        assertEquals(0.5, rsp.getTechnicalAgeMean());
        assertEquals(0.10, rsp.getTechnicalAgeStdDev());
        assertEquals(10.0 * 1.2, rsp.getEconomicLifetime());
        assertEquals((1 - 0.5) * (10.0 * 1.2), rsp.getRemainingLifetime());

        verify(bayesService).setWarrantyTime(36.0);
        verify(bayesService).updateBeliefs();
    }

    @Test
    @DisplayName("estimate should return SPARE_PARTS when commercially viable but has high early failure risk")
    void testEstimate_Success_CommercialViable_EarlyFailRisk_SparePartsDecision() {
        Integer deviceFamilyId = 400;

        ModelParameterSet mps = new ModelParameterSet();
        mps.setDefaultWarrantyMonths(12);
        mps.setMinSaleabilityGoodChance(0.50);
        mps.setMinSparePartsGood_Chance(0.50);
        mps.setMaxFailInWarrantyChance(0.05);
        when(deviceService.findLatestModelParameterSet()).thenReturn(mps);

        DeviceCategoryModel dcm = new DeviceCategoryModel();
        dcm.setWeibullScale(10.0);
        dcm.setWeibullShape(2.0);
        dcm.setWarrantyMonths(24);
        when(deviceService.findLatestModelByDeviceCategory(any(DeviceCategory.class))).thenReturn(dcm);

        BrandCategoryModel bcm = new BrandCategoryModel();
        bcm.setWeibullScaleFactor(1.0);
        bcm.setWeibullShapeFactor(1.0);
        when(deviceService.findLatestByBrandCategory(BrandCategory.B)).thenReturn(bcm);

        // Viable (0.52 > 0.50), but within margin (0.52 < 0.55) -> ORANGE
        when(bayesService.getSaleabilityPosterior()).thenReturn(0.52);
        // Harvestable (0.53 > 0.50), but within margin (0.53 < 0.55) -> ORANGE
        when(bayesService.getSparePartsQualityPosterior()).thenReturn(0.53);
        // High risk of early fail (0.10 > 0.05) -> riskOfEarlyFail = true
        when(bayesService.getDeviceFailInWarrantyPosterior()).thenReturn(0.10);
        when(bayesService.getEstimatedQualityPosterior()).thenReturn(0.70);
        when(bayesService.getTechnicalCondition()).thenReturn(TechnicalCondition.FAIR);
        when(bayesService.getRealTechnicalAgeMean()).thenReturn(0.7);
        when(bayesService.getRealTechnicalAgeStdDev()).thenReturn(0.20);

        DecisionRequestType request = new DecisionRequestType();

        Response response = deviceFamiliesResource.estimate(deviceFamilyId, request);

        assertNotNull(response);
        assertEquals(Response.Status.OK.getStatusCode(), response.getStatus());

        DecisionResponseType rsp = (DecisionResponseType) response.getEntity();
        assertNotNull(rsp);
        assertEquals(DecisionType.SPARE_PARTS, rsp.getDecision());
        assertEquals(0.70, rsp.getEstimatedQualityGood());
        assertEquals(0.52, rsp.getCommercialViabilityGood());
        assertEquals(TrafficLightType.ORANGE, rsp.getCommercialViabilityColor());
        assertEquals(0.53, rsp.getSparePartsQualityGood());
        assertEquals(TrafficLightType.ORANGE, rsp.getSparePartsQualityColor());
        assertEquals(0.10, rsp.getRiskOfEarlyFail());
        assertEquals(TrafficLightType.RED, rsp.getDeviceFailInWarrantyColor());
        assertEquals(TechnicalConditionType.FAIR, rsp.getTechnicalCondition());
        assertEquals(0.7, rsp.getTechnicalAgeMean());
        assertEquals(0.20, rsp.getTechnicalAgeStdDev());
        assertEquals(10.0 * 1.0, rsp.getEconomicLifetime());
        assertEquals((1 - 0.7) * (10.0 * 1.0), rsp.getRemainingLifetime());
    }

    @Test
    @DisplayName("getModelDecision should evaluate all decision logic permutations accurately")
    void testGetModelDecision_AllPermutations() {
        // Viable and no early failure risk -> REUSE
        assertEquals(RRRDecision.REUSE, deviceFamiliesResource.getModelDecision(true, false, false));
        assertEquals(RRRDecision.REUSE, deviceFamiliesResource.getModelDecision(true, true, false));

        // Viable with early failure risk, but spare parts harvestable -> SPARE_PARTS
        assertEquals(RRRDecision.SPARE_PARTS, deviceFamiliesResource.getModelDecision(true, true, true));

        // Viable with early failure risk and no spare parts -> RECYCLE
        assertEquals(RRRDecision.RECYCLE, deviceFamiliesResource.getModelDecision(true, false, true));

        // Not commercially viable, but spare parts harvestable -> SPARE_PARTS
        assertEquals(RRRDecision.SPARE_PARTS, deviceFamiliesResource.getModelDecision(false, true, false));
        assertEquals(RRRDecision.SPARE_PARTS, deviceFamiliesResource.getModelDecision(false, true, true));

        // Not commercially viable and no spare parts harvestable -> RECYCLE
        assertEquals(RRRDecision.RECYCLE, deviceFamiliesResource.getModelDecision(false, false, false));
        assertEquals(RRRDecision.RECYCLE, deviceFamiliesResource.getModelDecision(false, false, true));
    }

    @Test
    @DisplayName("estimate should correctly evaluate exact boundary values in getColorCategory")
    void testEstimate_Success_TrafficLightBoundaryConditions() {
        Integer deviceFamilyId = 500;

        ModelParameterSet mps = new ModelParameterSet();
        mps.setDefaultWarrantyMonths(12);
        mps.setMinSaleabilityGoodChance(0.50);
        mps.setMinSparePartsGood_Chance(0.50);
        mps.setMaxFailInWarrantyChance(0.05);
        when(deviceService.findLatestModelParameterSet()).thenReturn(mps);

        DeviceCategoryModel dcm = new DeviceCategoryModel();
        dcm.setWeibullScale(10.0);
        dcm.setWeibullShape(2.0);
        when(deviceService.findLatestModelByDeviceCategory(any(DeviceCategory.class))).thenReturn(dcm);

        BrandCategoryModel bcm = new BrandCategoryModel();
        bcm.setWeibullScaleFactor(1.0);
        bcm.setWeibullShapeFactor(1.0);
        when(deviceService.findLatestByBrandCategory(BrandCategory.B)).thenReturn(bcm);

        // Quality margin = 0.05, fail margin = 0.02
        // Commercial viability: cutoff = 0.50, cutoff + margin = 0.55.
        // Exact boundary for GREEN: probability == cutoff + margin (0.55)
        when(bayesService.getSaleabilityPosterior()).thenReturn(0.55);

        // Spare parts quality: cutoff = 0.50, cutoff + margin = 0.55.
        // Exact boundary for ORANGE: probability == cutoff (0.50)
        when(bayesService.getSparePartsQualityPosterior()).thenReturn(0.50);

        // Failure risk: cutoff = 1 - 0.05 = 0.95.
        // Just below cutoff for RED: 1 - riskOfFailure < cutoff.
        // Let riskOfFailure = 0.051 -> 1 - risk = 0.949 < 0.95 -> RED
        when(bayesService.getDeviceFailInWarrantyPosterior()).thenReturn(0.051);

        when(bayesService.getEstimatedQualityPosterior()).thenReturn(0.75);
        when(bayesService.getTechnicalCondition()).thenReturn(TechnicalCondition.GOOD);
        when(bayesService.getRealTechnicalAgeMean()).thenReturn(0.5);
        when(bayesService.getRealTechnicalAgeStdDev()).thenReturn(0.1);

        DecisionRequestType request = new DecisionRequestType();

        Response response = deviceFamiliesResource.estimate(deviceFamilyId, request);

        assertNotNull(response);
        assertEquals(Response.Status.OK.getStatusCode(), response.getStatus());

        DecisionResponseType rsp = (DecisionResponseType) response.getEntity();
        assertNotNull(rsp);
        assertEquals(TrafficLightType.GREEN, rsp.getCommercialViabilityColor());
        assertEquals(TrafficLightType.ORANGE, rsp.getSparePartsQualityColor());
        assertEquals(TrafficLightType.RED, rsp.getDeviceFailInWarrantyColor());
    }

    @Test
    @DisplayName("estimate should throw WebApplicationException with 500 status if service throws an exception")
    void testEstimate_InternalServerError() {
        when(deviceService.findLatestModelParameterSet()).thenThrow(new RuntimeException("Service failure"));

        WebApplicationException exception = assertThrows(WebApplicationException.class, () ->
                deviceFamiliesResource.estimate(1, new DecisionRequestType()));

        assertEquals(Response.Status.INTERNAL_SERVER_ERROR.getStatusCode(), exception.getResponse().getStatus());
        assertEquals("Error estimating the condition the device family", exception.getMessage());
    }
}
