package nl.saxion.e6.dss.web;

import jakarta.enterprise.context.SessionScoped;
import jakarta.inject.Inject;
import jakarta.inject.Named;
import nl.saxion.e6.dss.domain.AgeCategory;
import nl.saxion.e6.dss.domain.BrandCategory;
import nl.saxion.e6.dss.domain.DeviceCategoryModel;
import nl.saxion.e6.dss.domain.TechnicalCondition;
import nl.saxion.e6.dss.domain.UsageIntensity;
import nl.saxion.e6.dss.domain.VisualCondition;
import nl.saxion.e6.dss.service.BayesService;

import java.io.Serial;
import java.io.Serializable;


/**
 * The Bayes backing bean could also have been a stateful session bean. However, for the sake of simplicity, the
 * choice is made to place it in a session scoped bean. It can always be replaced with a stateful bean.
 *
 * @author Jaap Reitsma
 *
 */
@Named
@SessionScoped
//@Logging
public class BayesBacking implements Serializable {
    @Serial
    private static final long serialVersionUID = 2620263036021662114L;

    @Inject
    private BayesService bayesService;

    public BayesBacking() {
    }

    public void clearAllEvidence() {
        bayesService.clearAllEvidence();
    }

    public void setWarrantyTime(Double warrantyInMonths) {
        bayesService.setWarrantyTime(warrantyInMonths);
    }

    public void setWeibull(DeviceCategoryModel model) {
        bayesService.setWeibull(model.getWeibullScale(), model.getWeibullShape());
    }

    public void setBrandReputation(BrandCategory category) {
        bayesService.setBrandReputation(category);
    }

    public void setDeviceWorking(Boolean working) {
        bayesService.setDeviceWorking(working);
    }

    public void setAge(Double age) {
        bayesService.setAge(age);
    }

    public void setAgeCategory(AgeCategory category) {
        bayesService.setAgeCategory(category);
    }

    public void setVisualCondition(VisualCondition condition) {
        bayesService.setVisualCondition(condition);
    }

    public void setUsageIntensity(UsageIntensity usage) {
        bayesService.setUsageIntensity(usage);
    }

    public void updateBeliefs() {
        bayesService.updateBeliefs();
    }

    public double getSaleabilityPosterior() {
        return bayesService.getSaleabilityPosterior();
    }

    public double getSparePartsQualityPosterior() {
        return bayesService.getSparePartsQualityPosterior();
    }

    public double getDeviceFailInWarrantyPosterior() {
        return bayesService.getDeviceFailInWarrantyPosterior();
    }

    public double getEstimatedQualityPosterior() {
        return bayesService.getEstimatedQualityPosterior();
    }

    public double getRealTechnicalAgeMean() {
        return bayesService.getRealTechnicalAgeMean();
    }

    public double getRealTechnicalAgeStdDev() {
        return bayesService.getRealTechnicalAgeStdDev();
    }

    public TechnicalCondition getTechnicalCondition() {
        return bayesService.getTechnicalCondition();
    }


}