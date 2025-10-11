package nl.saxion.e6.dss.web;

import jakarta.annotation.PostConstruct;
import jakarta.enterprise.event.Observes;
import jakarta.enterprise.event.Reception;
import jakarta.faces.event.AjaxBehaviorEvent;
import jakarta.faces.model.SelectItem;
import jakarta.faces.view.ViewScoped;
import jakarta.inject.Inject;
import jakarta.inject.Named;
import nl.saxion.e6.dss.annotation.EuCategorization;
import nl.saxion.e6.dss.domain.*;
import nl.saxion.e6.dss.filter.Cursor;
import nl.saxion.e6.dss.filter.DeviceCategoryFilter;
import nl.saxion.e6.dss.filter.SortDirection;
import nl.saxion.e6.dss.service.DeviceService;
import nl.saxion.e6.dss.web.common.BackingBean;
import nl.saxion.e6.dss.web.util.FacesUtils;
import org.omnifaces.util.Faces;
import org.primefaces.event.FlowEvent;
import org.primefaces.event.SelectEvent;
import org.primefaces.event.SlideEndEvent;
import org.slf4j.Logger;

import java.io.Serial;
import java.io.Serializable;
import java.time.Instant;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Objects;

enum AgeSelection {
    RADIO, SLIDER;
}

/**
 * JSF bean for the device registration.
 *
 * @author Jaap Reitsma
 *
 */
@Named
@ViewScoped
//@Logging
public class DeviceRegistrationBacking extends BackingBean implements Serializable {
    @Serial
    private static final long serialVersionUID = 3519700713373872298L;
    @Inject
    private Logger logger;

    @Inject
    private DeviceService deviceService;
    @Inject
    private LocaleBacking localeBacking;
    @Inject
    private SettingsBacking settingsBacking;

    private final Instant startTime = Instant.now();
    private String selectedEuCategoryName;
    private final List<DeviceCategory> categories = new ArrayList<>();
    private DeviceCategory selectedDeviceCategory;
    private DeviceCategoryModel deviceCategoryModel;

    private Brand selectedBrand;
    private BrandCategory selectedBrandCategory;
    private final List<SelectItem> brandCategories = new ArrayList<>();
    private BrandCategoryModel brandCategoryModel;
    private String modelType;

    private DeviceType selectedDeviceType;

    private final List<SelectItem> ageCategories = new ArrayList<>();
    private AgeCategory selectedAgeCategory;
    private Integer selectedAge;
    private int maxAge;
    private AgeSelection ageSelection;

    private final List<SelectItem> visualConditions = new ArrayList<>();
    private VisualCondition selectedVisualCondition;

    private final List<SelectItem> usageIntensities = new ArrayList<>();
    private UsageIntensity selectedUsageIntensity;

    private ModelParameterSet modelParameterSet;
    private boolean busy;

    private RRRDecision expertDecision;
    private final List<SelectItem> decisions = new ArrayList<>();
    private String expertExplanation;

    private boolean entryStarted = false;
    private Device device;

    @Inject
    private BayesBacking bayesBacking;

    public DeviceRegistrationBacking() {
        String unknownLabel = FacesUtils.findLabel("msg", "UNKNOWN");
        brandCategories.add(new SelectItem(null, unknownLabel));
        Arrays.stream(BrandCategory.values()).forEach((bc) ->
                brandCategories.add(new SelectItem(bc, FacesUtils.findLabel("msg", bc.name())))
        );

        visualConditions.add(new SelectItem(null, unknownLabel));
        Arrays.stream(VisualCondition.values()).forEach((vc) ->
                visualConditions.add(new SelectItem(vc,
                        FacesUtils.findLabel("msg", vc.name()),
                        FacesUtils.findLabel("msg", vc.name() + ".desc"))
                )
        );

        usageIntensities.add(new SelectItem(null, unknownLabel));
        Arrays.stream(UsageIntensity.values()).forEach((ui) ->
                usageIntensities.add(new SelectItem(ui,
                        FacesUtils.findLabel("msg", ui.name()),
                        FacesUtils.findLabel("msg", ui.name() + ".desc"))
                )
        );

        Arrays.stream(RRRDecision.values()).forEach((dc) ->
                decisions.add(new SelectItem(dc,
                        FacesUtils.findLabel("msg", dc.name()),
                        FacesUtils.findLabel("msg", dc.name() + ".desc"))
                )
        );
    }

    @PostConstruct
    public void init() {
        device = new Device();
        modelParameterSet = deviceService.findLatestModelParameterSet();
    }

    public String getTrackerId() {
        return device.getTrackerId();
    }

    public String onFlowProcess(FlowEvent event) {
        String nextStep = event.getNewStep();
        if (Faces.isValidationFailed()) {
            return event.getOldStep();
        }
        if (nextStep.equals("device-category-tab") && selectedDeviceType != null) {
            String oldStep = event.getOldStep();
            if (oldStep.equals("brand-tab")) {
                nextStep = "age-tab";
            } else {
                nextStep = "brand-tab";
            }
        }
        // Add tracker ID once the first page has passed to avoid to many holes in the tracker ID sequence.
        if (device.getTrackerId() == null) {
            deviceService.addDeviceTrackerId(device);
        }
        entryStarted = true;
        return nextStep;
    }

    public boolean isEntryStarted() {
        return entryStarted;
    }

    public void refreshOnEuCategorizationChange(@Observes(notifyObserver = Reception.IF_EXISTS) @EuCategorization String category) {
        categories.clear();
    }

    public List<DeviceCategory> getCategories() {
        if (categories.isEmpty() && selectedEuCategoryName != null) {
//            logger.debug("getCategories() called with selectedEu6CategoryName {}", selectedEuCategoryName);
            var filter = new DeviceCategoryFilter(SortDirection.ASC);
            if (settingsBacking.isEu10CategorisationPreferred()) {
                filter.setCategoryEu10(selectedEuCategoryName);
            } else {
                filter.setCategoryEu6(selectedEuCategoryName);
            }
            filter.setStandardOnly(settingsBacking.isStandardCategoriesOnly());
            var cursor = new Cursor();
            categories.addAll(deviceService.getDeviceCategories(null, filter, cursor).getData());
            if (categories.size() == 1) {
                selectedDeviceCategory = categories.get(0);
            }
        }
        return categories;
    }

    public String getSelectedEuCategoryName() {
        return selectedEuCategoryName;
    }

    public void setSelectedEuCategoryName(String name) {
        selectedEuCategoryName = name;
//        selectedDeviceCategory = null;
        categories.clear();
    }

    public DeviceCategory getSelectedDeviceCategory() {
        return selectedDeviceCategory;
    }

    public void setSelectedDeviceCategory(DeviceCategory category) {
        selectedDeviceCategory = category;
        if (category == null) {
            return;
        }
        try {
            deviceCategoryModel = deviceService.findLatestByDeviceCategory(category);
            ageCategories.clear();
            ageCategories.addAll(createAgeCategories(deviceCategoryModel.getWeibullScale()));
            maxAge = findAverageAge(AgeCategory.ANTIQUE) + 1;
            bayesBacking.setWeibull(deviceCategoryModel.getWeibullScale(), deviceCategoryModel.getWeibullShape());
            Integer warrantyMonths = deviceCategoryModel.getWarrantyMonths();
            if (warrantyMonths == null) {
                warrantyMonths = modelParameterSet.getDefaultWarrantyMonths();
            }
            bayesBacking.setWarrantyTime(Double.valueOf(warrantyMonths));
            bayesBacking.setDeviceWorking(true);
            // The next call takes 1-3 seconds!
            bayesBacking.updateBeliefs();
        } catch (Exception ex) {
            FacesUtils.addError("Error retrieving latest device category model", ex, logger);
        }
    }

    public Brand getSelectedBrand() {
        return selectedBrand;
    }

    public void setSelectedBrand(Brand selectedBrand) {
        this.selectedBrand = selectedBrand;
        if (this.selectedBrand != null) {
            setSelectedBrandCategory(selectedBrand.getBrandCategory());
        } else {
            setSelectedBrandCategory(null);
        }
    }

    public List<Brand> completeBrandList(String query) {
        return deviceService.searchBrand(query);
    }

    public void handleSelectBrand(SelectEvent<Brand> event) {
        this.selectedBrand = event.getObject();
        logger.debug("handleSelectBrand - Selected brand is: {}", selectedBrand != null ? selectedBrand.getId() : "<null>");
        if (this.selectedBrand != null) {
            setSelectedBrandCategory(selectedBrand.getBrandCategory());
        } else {
            setSelectedBrandCategory(null);
        }
    }

    public DeviceType getSelectedDeviceType() {
        return selectedDeviceType;
    }

    public void setSelectedDeviceType(DeviceType selectedDeviceType) {
        this.selectedDeviceType = selectedDeviceType;
        if (this.selectedDeviceType == null) {
            setSelectedEuCategoryName(null);
            setSelectedDeviceCategory(null);
        }
    }

    public List<DeviceType> completeDeviceTypeList(String query) {
        return deviceService.searchDeviceType(query);
    }

    public void handleSelectDeviceType(SelectEvent<DeviceType> event) {
        this.selectedDeviceType = event.getObject();
        logger.debug("handleSelectDeviceType - Selected type is: {}", selectedDeviceType != null ? selectedDeviceType.getId() : "<null>");
        if (this.selectedDeviceType != null) {
            // Lookup the device category
            DeviceCategory dc = deviceService.findDeviceCategory(selectedDeviceType.getDeviceCategory().getId());
            if (settingsBacking.isEu10CategorisationPreferred()) {
                setSelectedEuCategoryName(dc.getCategoryEu10());
            } else {
                setSelectedEuCategoryName(dc.getCategoryEu6());
            }
            setSelectedDeviceCategory(dc);
        } else {
            setSelectedDeviceCategory(null);
            setSelectedEuCategoryName(null);
        }
    }

    public DeviceCategoryModel getDeviceCategoryModel() {
        return deviceCategoryModel;
    }

    public BrandCategoryModel getBrandCategoryModel() {
        return brandCategoryModel;
    }

    public String getModelType() {
        return modelType;
    }

    public void setModelType(String modelType) {
        this.modelType = modelType;
    }

    // This series is correlated to the AgeCategory enum values!
    private static final double[] ageSeries = {0.3, 0.7, 1.0, 1.5};

    private List<SelectItem> createAgeCategories(double scale) {
        ArrayList<SelectItem> sc = new ArrayList<>();
        int prevMax = 0;
        sc.add(new SelectItem(null, FacesUtils.findLabel("msg", "UNKNOWN")));
        for (int ix = 0; ix < ageSeries.length; ix++) {
            double v = ageSeries[ix];
            int mn = prevMax;
            int mx = Math.toIntExact(Math.round((float) v * scale));
            AgeCategory ac = AgeCategory.values()[ix];
            String label = String.format("%s (%d - %d)", FacesUtils.findLabel("msg", ac.name()), mn, mx);
            sc.add(new SelectItem(ac.name(), label));
            prevMax = mx;
        }
        AgeCategory ac = AgeCategory.values()[ageSeries.length];
        String label = String.format("%s (%d+)", FacesUtils.findLabel("msg", ac.name()), prevMax);
        sc.add(new SelectItem(ac, label));
//        for (int ix = 0; ix < sc.size(); ix++) {
//            System.out.printf("%d. %s\n", ix, sc.get(ix));
//        }

        return sc;
    }

    private AgeCategory findAgeCategory(Integer age) {
        if (age == null) {
            return null;
        }
        double normAge = age / deviceCategoryModel.getWeibullScale();
        int ix;
        for (ix = 0; ix < ageSeries.length; ix++) {
            if (normAge < ageSeries[ix]) {
                break;
            }
        }
        return ix < ageSeries.length ? AgeCategory.values()[ix] : AgeCategory.ANTIQUE;
    }

    private Integer findAverageAge(AgeCategory ac) {
        if (ac == null) {
            return null;
        }
        int ix = ac.ordinal();
        double age;
        if (ix >= ageSeries.length) {
            age = ageSeries[ageSeries.length - 1] * 1.2 * deviceCategoryModel.getWeibullScale();
        } else {
            double upperAge = ageSeries[ix];
            double lowerAge = ix > 0 ? ageSeries[ix - 1] : 0;
            age = (lowerAge + ((upperAge - lowerAge) / 2)) * deviceCategoryModel.getWeibullScale();
        }
        return Math.toIntExact(Math.round(age));
    }

    public void updateAgeCategory(AgeCategory selectedAgeCategory) {
        logger.debug("updateAgeCategory called");
        this.selectedAgeCategory = selectedAgeCategory;
    }

    public void updateAge(Integer age) {
        logger.debug("updateAge called");
        if (!Objects.equals(age, selectedAge)) {
            this.selectedAge = age;
            bayesBacking.setAge(age == null ? null : Double.valueOf(age));
            bayesBacking.updateBeliefs();
        }
    }

    public void onSlideEnd(SlideEndEvent event) {
        int value = (int) event.getValue();
        logger.debug("onSlideEnd called: age = {}", value);
        setSelectedAge(value);
        updateAgeCategory(findAgeCategory(value));
    }

    public Integer getSelectedAge() {
        return selectedAge;
    }

    public void setSelectedAge(Integer age) {
        logger.debug("setSelectedAge({}) called", age);
        updateAge(age);
//        updateAgeCategory(findAgeCategory(age));
    }

    public void handleSelectAgeCategory(AjaxBehaviorEvent event) {
        logger.debug("handleSelectAgeCategory called");
        ageSelection = AgeSelection.RADIO;
        // At this point the age category is already set
        updateAge(findAverageAge(selectedAgeCategory));

    }

    public AgeCategory getSelectedAgeCategory() {
        return selectedAgeCategory;
    }

    public void setSelectedAgeCategory(AgeCategory ac) {
        logger.debug("setSelectedAgeCategory({}) called", ac);
//        if (ageSelection == AgeSelection.RADIO) {
        updateAgeCategory(ac);
//            updateAge(findAverageAge(ac));
//        }
        // bayesBacking.setAgeCategory(selectedAgeCategory);
        // bayesBacking.updateBeliefs();
    }

    public List<SelectItem> getAgeCategories() {
        return ageCategories;
    }

    public int getMaxAge() {
        return maxAge;
    }

    public List<SelectItem> getVisualConditions() {
        return visualConditions;
    }

    public void setSelectedVisualCondition(VisualCondition selectedVisualCondition) {
        this.selectedVisualCondition = selectedVisualCondition;
        bayesBacking.setVisualCondition(selectedVisualCondition);
        bayesBacking.updateBeliefs();
    }

    public VisualCondition getSelectedVisualCondition() {
        return selectedVisualCondition;
    }

    public List<SelectItem> getUsageIntensities() {
        return usageIntensities;
    }

    public UsageIntensity getSelectedUsageIntensity() {
        return selectedUsageIntensity;
    }

    public void setSelectedUsageIntensity(UsageIntensity selectedUsageIntensity) {
        this.selectedUsageIntensity = selectedUsageIntensity;
        bayesBacking.setUsageIntensity(selectedUsageIntensity);
        bayesBacking.updateBeliefs();
//        var v = bayesBacking.getMostProbableValue("realTechnicalAge");
//        var t_age = v * deviceCategoryModel.getWeibullScale();
        var mta = bayesBacking.getNodeMean("realTechnicalAge");
        var eco_lifetime = deviceCategoryModel.getWeibullScale() * brandCategoryModel.getWeibullScaleFactor();
        var rem_lifetime = (1 - mta) * eco_lifetime;
        logger.debug("Mean realtechnicalAge = {} {} years, remaining {} years", mta, eco_lifetime, rem_lifetime);
//        bayesBacking.dumpEquationValues("realTechnicalAge");
    }

    public List<SelectItem> getBrandCategories() {
        return brandCategories;
    }

    public BrandCategory getSelectedBrandCategory() {
        return selectedBrandCategory;
    }

    public void setSelectedBrandCategory(BrandCategory category) {
        this.selectedBrandCategory = category;
        try {
            bayesBacking.setBrandReputation(category);
            if (category != null) {
                brandCategoryModel = deviceService.findLatestByBrandCategory(category);
            } else {
                brandCategoryModel = null;
            }
//            bayesBacking.setBrandReputationFactors(model.getWeibullScaleFactor(), model.getWeibullShapeFactor());
        } catch (Exception ex) {
            FacesUtils.addError("Error looking up brand reputation model", ex, logger);
        }
    }

    private static final double qualityMargin = 0.05;
    private static final double failMargin = 0.02;

    public String getEstimatedQualityColor() {
        var prob = bayesBacking.getEstimatedQualityPosterior();
        var t = 0.5;
        return prob >= t + qualityMargin ? "green" : (prob >= t ? "orange" : "red");
    }

    public String getSaleabilityColor() {
        var prob = bayesBacking.getSaleabilityPosterior();
//        logger.debug("Prob(Saleability) = {}", prob);
        var t = modelParameterSet.getMinSaleabilityGoodChance();
        return prob >= t + qualityMargin ? "green" : (prob >= t ? "orange" : "red");
    }

    public String getSparePartsQualityColor() {
        var prob = bayesBacking.getSparePartsQualityPosterior();
//        logger.debug("Prob(Spare parts quality) = {}", prob);
        var t = modelParameterSet.getMinSparePartsGood_Chance();
        return prob >= t + qualityMargin ? "green" : (prob >= t ? "orange" : "red");
    }

    public String getDeviceFailInWarrantyColor() {
        var prob = bayesBacking.getDeviceFailInWarrantyPosterior();
//        logger.debug("Prob(Device Fail in Warranty) = {}", prob);
        var t = modelParameterSet.getMaxFailInWarrantyChance();
        return prob <= t - failMargin ? "green" : (prob <= t ? "orange" : "red");
    }

    public int getWarrantyPeriod() {
        return deviceCategoryModel != null && deviceCategoryModel.getWarrantyMonths() != null
                ? deviceCategoryModel.getWarrantyMonths()
                : modelParameterSet.getDefaultWarrantyMonths();
    }

    public List<SelectItem> getDecisions() {
        return decisions;
    }

    public RRRDecision getExpertDecision() {
        return expertDecision;
    }

    public void setExpertDecision(RRRDecision decision) {
        this.expertDecision = decision;
    }

    public RRRDecision getModelDecision() {
        var commercialViable = bayesBacking.getSaleabilityPosterior() > modelParameterSet.getMinSaleabilityGoodChance();
        var sparePartsHarvestable = bayesBacking.getSparePartsQualityPosterior() > modelParameterSet.getMinSparePartsGood_Chance();
        var riskOfEarlyFail = bayesBacking.getDeviceFailInWarrantyPosterior() > modelParameterSet.getMaxFailInWarrantyChance();

        RRRDecision decision = RRRDecision.RECYCLE;
        if (commercialViable && !riskOfEarlyFail) {
            decision = RRRDecision.REUSE;
        } else if (sparePartsHarvestable && settingsBacking.isSupportSparePartsHarvesting()) {
            decision = RRRDecision.SPARE_PARTS;
        }
        return decision;
    }

    public String getExpertExplanation() {
        return expertExplanation;
    }

    public void setExpertExplanation(String explanation) {
        this.expertExplanation = explanation;
    }

    public ModelParameterSet getModelParameterSet() {
        return modelParameterSet;
    }

    public Device getDevice() {
        return device;
    }

    public String saveRegistration() {
        logger.debug("saveRegistration() called");
        var now = Instant.now();
        var d = device;
        d.setBrand(selectedBrand);
        d.setBrandCategory(selectedBrandCategory);
        d.setCategory(selectedDeviceCategory);
        d.setDeviceType(selectedDeviceType);
        d.setExpertDecision(expertDecision);
        d.setExpertExplanation(expertExplanation);
        if (expertDecision != null) {
            d.setExpertReviewTime(now);
        }
        d.setEntryTime(now);
        d.setModelType(modelType);
        d.setVisualCondition(selectedVisualCondition);
        d.setProductionDate(LocalDate.now().minusYears(selectedAge));
        d.setProductionDateIsEstimated(true);
        d.setUsageIntensity(selectedUsageIntensity);
        d.setIntakeDurationSecs(Math.toIntExact(now.getEpochSecond() - startTime.getEpochSecond()));

        var da = new DeviceAnalysis();
        da.setAnalysisTime(now);
        da.setAgeCategory(selectedAgeCategory);
        da.setDeviceFailDuringWarranty(bayesBacking.getDeviceFailInWarrantyPosterior());
        da.setModelDecision(getModelDecision());
        da.setEstimatedQualityGood(bayesBacking.getEstimatedQualityPosterior());
        da.setSaleability(bayesBacking.getSaleabilityPosterior());
        da.setSparePartsQuality(bayesBacking.getSparePartsQualityPosterior());
        da.setTechnicalCondition(bayesBacking.getTechnicalCondition());
        da.setRealTechnicalAgeMean(bayesBacking.getRealTechnicalAgeMean());
        da.setRealTechnicalAgeStdDev(bayesBacking.getRealTechnicalAgeStdDev());
        String outcome = null;
        try {
            deviceService.saveDevice(d, da);
            bayesBacking.clearAllEvidence();
            outcome = "device-registration.html?faces-redirect=true";
        } catch (Exception e) {
            FacesUtils.addError("Error saving device registration", e, logger);
        }
        return outcome;
    }
}
