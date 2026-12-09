package nl.saxion.e6.dss.resource.v1;

import jakarta.annotation.security.PermitAll;
import jakarta.enterprise.context.RequestScoped;
import jakarta.inject.Inject;
import jakarta.persistence.NoResultException;
import jakarta.ws.rs.WebApplicationException;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.core.Response.Status;
import nl.saxion.e6.dss.api.DeviceFamiliesApi;
import nl.saxion.e6.dss.api.model.BrandCategoryType;
import nl.saxion.e6.dss.api.model.DecisionRequestType;
import nl.saxion.e6.dss.api.model.DecisionResponseType;
import nl.saxion.e6.dss.api.model.DecisionType;
import nl.saxion.e6.dss.api.model.DeviceFamilyType;
import nl.saxion.e6.dss.api.model.TechnicalConditionType;
import nl.saxion.e6.dss.api.model.TrafficLightType;
import nl.saxion.e6.dss.domain.AgeCategory;
import nl.saxion.e6.dss.domain.BrandCategory;
import nl.saxion.e6.dss.domain.DeviceCategory;
import nl.saxion.e6.dss.domain.RRRDecision;
import nl.saxion.e6.dss.domain.UsageIntensity;
import nl.saxion.e6.dss.domain.VisualCondition;
import nl.saxion.e6.dss.filter.Cursor;
import nl.saxion.e6.dss.filter.DeviceCategoryFilter;
import nl.saxion.e6.dss.service.BayesService;
import nl.saxion.e6.dss.service.DeviceService;
import org.slf4j.Logger;

import java.util.Collections;
import java.util.List;

@PermitAll
@RequestScoped
public class DeviceFamiliesResource implements DeviceFamiliesApi {

    @Inject
    private DeviceService deviceService;
    @Inject
    private Logger logger;
    @Inject
    private BayesService bayesService;

    private DeviceFamilyType map(DeviceCategory deviceCategory) {
        return new DeviceFamilyType()
                .id(deviceCategory.getId())
                .categoryEu6(deviceCategory.getCategoryEu6())
                .categoryEu10(deviceCategory.getCategoryEu10())
                .displayName(deviceCategory.getDisplayName())
                .explanation(deviceCategory.getExplanation())
                .standard(deviceCategory.isStandard());
    }

    @Override
    public Response getDeviceFamily(Long deviceFamilyId) {
        logger.debug("Getting device family id {}", deviceFamilyId);
        try {
            var family = deviceService.findDeviceCategory(deviceFamilyId);
            return Response.ok(map(family)).build();
        } catch (NoResultException e) {
            logger.warn("Device family not found: {}", deviceFamilyId);
            return Response.status(Status.NOT_FOUND).build();
        } catch (Exception e) {
            logger.error("Error retrieving device family with id {}", deviceFamilyId, e);
            return Response.status(Status.INTERNAL_SERVER_ERROR).build();
        }
    }

    @Override
    public Response searchDeviceFamilies(
            String categoryEu6, String categoryEu10, Boolean standardOnly) {
        try {
            var filter = new DeviceCategoryFilter();
            filter.setCategoryEu6(categoryEu6);
            filter.setCategoryEu10(categoryEu10);
            if (standardOnly != null) {
                filter.setStandardOnly(standardOnly);
            }
            var paged = deviceService.getDeviceCategories(null, filter, new Cursor());
            List<DeviceCategory> results =
                    paged.getData() != null ? paged.getData() : Collections.emptyList();
            return Response.ok(results.stream().map(this::map)).build();
        } catch (Exception e) {
            logger.error("Error searching device families", e);
            return Response.status(Status.INTERNAL_SERVER_ERROR).build();
        }
    }

    private TrafficLightType getColorCategory(double cutoff, double margin, double probability) {
        return probability >= cutoff + margin ? TrafficLightType.GREEN :
                (probability >= cutoff ? TrafficLightType.ORANGE : TrafficLightType.RED);
    }

    public RRRDecision getModelDecision(boolean commercialViable, boolean sparePartsHarvestable, boolean riskOfEarlyFail) {
        RRRDecision decision = RRRDecision.RECYCLE;
        if (commercialViable && !riskOfEarlyFail) {
            decision = RRRDecision.REUSE;
        } else if (sparePartsHarvestable) {
            decision = RRRDecision.SPARE_PARTS;
        }
        return decision;
    }

    private void logEstimationRequest(Integer deviceFamilyId, DecisionRequestType decisionRequestType) {
        StringBuilder sb = new StringBuilder();
        sb.append("unu-key: ").append(deviceFamilyId);
        if (decisionRequestType.getWarrantyMonths() != null) {
            sb.append(" warrantyMonths: ").append(decisionRequestType.getWarrantyMonths());
        }
        if (decisionRequestType.getBrandCategory() != null) {
            sb.append(" brandCategory: ").append(decisionRequestType.getBrandCategory());
        }
        if (decisionRequestType.getAge() != null) {
            sb.append(" age: ").append(decisionRequestType.getAge());
        } else if (decisionRequestType.getAgeCategory() != null) {
            sb.append(" ageCategory: ").append(decisionRequestType.getAgeCategory());
        }
        if (decisionRequestType.getVisualCondition() != null) {
            sb.append(" visualCondition: ").append(decisionRequestType.getVisualCondition());
        }
        if (decisionRequestType.getUsageIntensity() != null) {
            sb.append(" usageIntensity: ").append(decisionRequestType.getUsageIntensity());
        }
        logger.info("Estimate: {}", sb);
    }

    private void logEstimationResponse(Integer deviceFamilyId, DecisionResponseType rsp) {
        StringBuilder sb = new StringBuilder();
        sb.append("unu-key: ").append(deviceFamilyId);
        sb.append(" decision: ").append(rsp.getDecision());
        sb.append(" earlyFail: ").append(rsp.getDeviceFailInWarrantyColor());
        sb.append(" commercialViable: ").append(rsp.getCommercialViabilityColor());
        sb.append(" sparePartsQuality: ").append(rsp.getSparePartsQualityColor());
        logger.info("Estimate response: {}", sb);
    }

    private static <T> T getValue(T value, T defaultValue) {
        return value != null ? value : defaultValue;
    }

    @Override
    public Response estimate(Integer deviceFamilyId, DecisionRequestType decisionRequestType) {
        logEstimationRequest(deviceFamilyId, decisionRequestType);

        try {
            var modelParameterSet = deviceService.findLatestModelParameterSet();
            var deviceCategory = new DeviceCategory(Long.valueOf(deviceFamilyId));
            var deviceCategoryModel = deviceService.findLatestModelByDeviceCategory(deviceCategory);
            bayesService.setWeibull(deviceCategoryModel.getWeibullScale(), deviceCategoryModel.getWeibullShape());

            Integer warrantyMonths = getValue(decisionRequestType.getWarrantyMonths(),
                    getValue(deviceCategoryModel.getWarrantyMonths(), modelParameterSet.getDefaultWarrantyMonths()));
            bayesService.setWarrantyTime(Double.valueOf(warrantyMonths));

            BrandCategory brandCategory = BrandCategory.valueOf(getValue(decisionRequestType.getBrandCategory(), BrandCategoryType.B).name());

            var brandCategoryModel = deviceService.findLatestByBrandCategory(brandCategory);
            bayesService.setBrandReputation(brandCategory);
            bayesService.setDeviceWorking(true);
            if (decisionRequestType.getAge() != null) {
                bayesService.setAge(Double.valueOf(decisionRequestType.getAge()));
            } else if (decisionRequestType.getAgeCategory() != null) {
                bayesService.setAgeCategory(AgeCategory.valueOf(decisionRequestType.getAgeCategory().name()));
            }
            if (decisionRequestType.getVisualCondition() != null) {
                bayesService.setVisualCondition(VisualCondition.valueOf(decisionRequestType.getVisualCondition().name()));
            }
            if (decisionRequestType.getUsageIntensity() != null) {
                bayesService.setUsageIntensity(UsageIntensity.valueOf(decisionRequestType.getUsageIntensity().name()));
            }
            // The next call takes 1-3 seconds!
            bayesService.updateBeliefs();

            DecisionResponseType rsp = new DecisionResponseType();
            rsp.setEstimatedQualityGood(bayesService.getEstimatedQualityPosterior());

            double qualityMargin = getValue(decisionRequestType.getQualityMargin(), 0.05);
            double failMargin = getValue(decisionRequestType.getFailMargin(), 0.02);

            double minCommercialViability = getValue(decisionRequestType.getMinCommercialViabilityThreshold(), modelParameterSet.getMinSaleabilityGoodChance());
            var commercialViableProbability = bayesService.getSaleabilityPosterior();
            rsp.setCommercialViabilityGood(commercialViableProbability);
            rsp.setCommercialViabilityColor(getColorCategory(minCommercialViability, qualityMargin, commercialViableProbability));

            double minSparePartsQuality = getValue(decisionRequestType.getMinSparePartsQualityThreshold(), modelParameterSet.getMinSparePartsGood_Chance());
            var sparePartsGoodProbability = bayesService.getSparePartsQualityPosterior();
            rsp.setSparePartsQualityGood(sparePartsGoodProbability);
            rsp.setSparePartsQualityColor(getColorCategory(minSparePartsQuality, qualityMargin, sparePartsGoodProbability));

            double maxRiskOfFailure = getValue(decisionRequestType.getMaxFailInWarrantyChance(), modelParameterSet.getMaxFailInWarrantyChance());
            var riskOfFailure = bayesService.getDeviceFailInWarrantyPosterior();
            rsp.setRiskOfEarlyFail(riskOfFailure);
            rsp.setDeviceFailInWarrantyColor(getColorCategory(1 - maxRiskOfFailure, failMargin, 1 - riskOfFailure));

            rsp.setTechnicalCondition(TechnicalConditionType.fromValue(bayesService.getTechnicalCondition().name()));
            var mta = bayesService.getRealTechnicalAgeMean();
            var eco_lifetime = deviceCategoryModel.getWeibullScale() * brandCategoryModel.getWeibullScaleFactor();
            var rem_lifetime = mta < 1 ? (1 - mta) * eco_lifetime : 0;
            rsp.setTechnicalAgeMean(mta);
            rsp.setTechnicalAgeStdDev(bayesService.getRealTechnicalAgeStdDev());
            rsp.setEconomicLifetime(eco_lifetime);
            rsp.setRemainingLifetime(rem_lifetime);

            var commercialViable = commercialViableProbability > minCommercialViability;
            var sparePartsHarvestable = sparePartsGoodProbability > minSparePartsQuality;
            var riskOfEarlyFail = riskOfFailure > maxRiskOfFailure;
            RRRDecision decision = getModelDecision(commercialViable, sparePartsHarvestable, riskOfEarlyFail);
            rsp.setDecision(DecisionType.fromValue(decision.name()));

            logEstimationResponse(deviceFamilyId, rsp);
            return Response.ok(rsp).build();
        } catch (Exception e) {
            throw new WebApplicationException("Error estimating the condition the device family", e);
        }
    }

}
