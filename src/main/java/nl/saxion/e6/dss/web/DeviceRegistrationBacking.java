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
import nl.saxion.e6.dss.domain.AgeCategory;
import nl.saxion.e6.dss.domain.Brand;
import nl.saxion.e6.dss.domain.BrandCategory;
import nl.saxion.e6.dss.domain.BrandCategoryModel;
import nl.saxion.e6.dss.domain.Device;
import nl.saxion.e6.dss.domain.DeviceAnalysis;
import nl.saxion.e6.dss.domain.DeviceCategory;
import nl.saxion.e6.dss.domain.DeviceCategoryModel;
import nl.saxion.e6.dss.domain.DeviceImage;
import nl.saxion.e6.dss.domain.DeviceType;
import nl.saxion.e6.dss.domain.FileDescriptor;
import nl.saxion.e6.dss.domain.ModelParameterSet;
import nl.saxion.e6.dss.domain.RRRDecision;
import nl.saxion.e6.dss.domain.UsageIntensity;
import nl.saxion.e6.dss.domain.VisualCondition;
import nl.saxion.e6.dss.filter.Cursor;
import nl.saxion.e6.dss.filter.DeviceCategoryFilter;
import nl.saxion.e6.dss.filter.SortDirection;
import nl.saxion.e6.dss.service.DeviceService;
import nl.saxion.e6.dss.service.FileManager;
import nl.saxion.e6.dss.service.UserService;
import nl.saxion.e6.dss.web.common.BackingBean;
import nl.saxion.e6.dss.web.util.FacesUtils;
import org.omnifaces.util.Faces;
import org.primefaces.event.CaptureEvent;
import org.primefaces.event.FlowEvent;
import org.primefaces.event.SelectEvent;
import org.primefaces.event.SlideEndEvent;
import org.slf4j.Logger;

import java.io.IOException;
import java.io.Serial;
import java.io.Serializable;
import java.time.Instant;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;

enum AgeSelection {
    RADIO, SLIDER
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
    private FileManager fileManager;
    @Inject
    private UserService userService;
    @Inject
    private LocaleBacking localeBacking;
    @Inject
    private SettingsBacking settingsBacking;

    private final Instant startTime = Instant.now();
    private String selectedEuCategoryName;
    private final List<DeviceCategory> categories = new ArrayList<>();

    private DeviceCategoryModel deviceCategoryModel;

    private final List<SelectItem> brandCategories = new ArrayList<>();
    private BrandCategoryModel brandCategoryModel;

    private final List<SelectItem> ageCategories = new ArrayList<>();
    private Integer selectedAge;
    private int maxAge;
    private AgeSelection ageSelection;

    private final List<SelectItem> visualConditions = new ArrayList<>();

    private final List<SelectItem> usageIntensities = new ArrayList<>();

    private ModelParameterSet modelParameterSet;

    private final List<SelectItem> decisions = new ArrayList<>();

    private Device device;
    private final List<DeviceImage> deviceImages = new ArrayList<>();
    private final List<FileDescriptor> deviceImageFiles = new ArrayList<>();

    @Inject
    private BayesBacking bayesBacking;

    @Inject
    private AuthBacking authBacking;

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
        logger.debug("init() called. Is Postback request: {}", Faces.isPostback());
        device = new Device();
        modelParameterSet = deviceService.findLatestModelParameterSet();
        var usr = authBacking.createFromSecurityContext();
        var dbUser = userService.findUser(usr.getEmailAddress(), usr.getIssuer());
        var user = dbUser.orElseGet(() -> userService.createUser(usr));
        device.setCreatedBy(user);
    }

    public String onFlowProcess(FlowEvent event) {
        String nextStep = event.getNewStep();
        if (Faces.isValidationFailed()) {
            return event.getOldStep();
        }
        if (nextStep.equals("device-category-tab") && device.getDeviceType() != null) {
            String oldStep = event.getOldStep();
            if (oldStep.equals("brand-tab")) {
                nextStep = "age-tab";
            } else {
                nextStep = "brand-tab";
            }
        }
        // Add tracker ID once the first page has passed to avoid too many holes in the tracker ID sequence.
        if (device.getTrackerId() == null) {
            deviceService.addDeviceTrackerId(device);
        }
        return nextStep;
    }

    public String getTrackerId() {
        return device.getTrackerId();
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
                device.setCategory(categories.getFirst());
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
        return device.getCategory();
    }

    public void setSelectedDeviceCategory(DeviceCategory category) {
        logger.debug("setSelectedDeviceCategory({}) called", category);
        device.setCategory(category);
        if (category == null) {
            return;
        }
        try {
            deviceCategoryModel = deviceService.findLatestModelByDeviceCategory(category);
            ageCategories.clear();
            ageCategories.addAll(createAgeCategories(deviceCategoryModel));
            maxAge = findAverageAge(AgeCategory.ANTIQUE, deviceCategoryModel) + 1;
            bayesBacking.setWeibull(deviceCategoryModel);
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
        return device.getBrand();
    }

    public void setSelectedBrand(Brand selectedBrand) {
        device.setBrand(selectedBrand);
        if (selectedBrand != null) {
            setSelectedBrandCategory(selectedBrand.getBrandCategory());
        } else {
            setSelectedBrandCategory(null);
        }
    }

    public List<Brand> searchBrandList(String query) {
        return deviceService.searchBrand(query);
    }

    public void handleSelectBrand(SelectEvent<Brand> event) {
        final Brand b = event.getObject();
        device.setBrand(b);
        logger.debug("handleSelectBrand - Selected brand is: {}", b != null ? b.getId() : "<null>");
        if (b != null) {
            setSelectedBrandCategory(device.getBrand().getBrandCategory());
        } else {
            setSelectedBrandCategory(null);
        }
    }

    public DeviceType getSelectedDeviceType() {
        return device.getDeviceType();
    }

    public void setSelectedDeviceType(DeviceType selectedDeviceType) {
        device.setDeviceType(selectedDeviceType);
        if (selectedDeviceType == null) {
            setSelectedEuCategoryName(null);
            setSelectedDeviceCategory(null);
        }
    }

    public List<DeviceType> completeDeviceTypeList(String query) {
        return deviceService.searchDeviceType(query);
    }

    public void handleSelectDeviceType(SelectEvent<DeviceType> event) {
        final DeviceType dt = event.getObject();
        device.setDeviceType(dt);
        logger.debug("handleSelectDeviceType - Selected type is: {}", dt != null ? dt.getId() : "<null>");
        if (dt != null) {
            // Lookup the device category
            DeviceCategory dc = deviceService.findDeviceCategory(dt.getDeviceCategory().getId());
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
        return device.getModelType();
    }

    public void setModelType(String modelType) {
        device.setModelType(modelType);
    }

    // This series is correlated to the AgeCategory enum values!
    private static final double[] ageSeries = {0.3, 0.7, 1.0, 1.5};

    private List<SelectItem> createAgeCategories(DeviceCategoryModel model) {
        ArrayList<SelectItem> sc = new ArrayList<>();
        int prevMax = 0;
        sc.add(new SelectItem(null, FacesUtils.findLabel("msg", "UNKNOWN")));
        for (int ix = 0; ix < ageSeries.length; ix++) {
            double v = ageSeries[ix];
            int mn = prevMax;
            int mx = Math.toIntExact(Math.round((float) v * model.getWeibullScale()));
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

    private AgeCategory findAgeCategory(Integer age, DeviceCategoryModel deviceCategoryModel) {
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

    private Integer findAverageAge(AgeCategory ac, DeviceCategoryModel deviceCategoryModel) {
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
        device.setAgeCategory(selectedAgeCategory);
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
        updateAgeCategory(findAgeCategory(value, deviceCategoryModel));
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
        updateAge(findAverageAge(device.getAgeCategory(), deviceCategoryModel));

    }

    public AgeCategory getSelectedAgeCategory() {
        return device.getAgeCategory();
    }

    public void setSelectedAgeCategory(AgeCategory ac) {
        logger.debug("setSelectedAgeCategory({}) called", ac);
        updateAgeCategory(ac);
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
        device.setVisualCondition(selectedVisualCondition);
        bayesBacking.setVisualCondition(selectedVisualCondition);
        bayesBacking.updateBeliefs();
    }

    public VisualCondition getSelectedVisualCondition() {
        return device.getVisualCondition();
    }

    public List<SelectItem> getUsageIntensities() {
        return usageIntensities;
    }

    public UsageIntensity getSelectedUsageIntensity() {
        return device.getUsageIntensity();
    }

    public void setSelectedUsageIntensity(UsageIntensity selectedUsageIntensity) {
        device.setUsageIntensity(selectedUsageIntensity);
        bayesBacking.setUsageIntensity(selectedUsageIntensity);
        bayesBacking.updateBeliefs();
//        var v = bayesBacking.getMostProbableValue("realTechnicalAge");
//        var t_age = v * deviceCategoryModel.getWeibullScale();
        var mta = bayesBacking.getRealTechnicalAgeMean();
        var eco_lifetime = deviceCategoryModel.getWeibullScale() * brandCategoryModel.getWeibullScaleFactor();
        var rem_lifetime = (1 - mta) * eco_lifetime;
        logger.debug("Mean realtechnicalAge = {} {} years, remaining {} years", mta, eco_lifetime, rem_lifetime);
//        bayesBacking.dumpEquationValues("realTechnicalAge");
    }

    public List<SelectItem> getBrandCategories() {
        return brandCategories;
    }

    public BrandCategory getSelectedBrandCategory() {
        return device.getBrandCategory();
    }

    public void setSelectedBrandCategory(BrandCategory category) {
        device.setBrandCategory(category);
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
        return device.getExpertDecision();
    }

    public void setExpertDecision(RRRDecision decision) {
        device.setExpertDecision(decision);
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
        return device.getExpertExplanation();
    }

    public void setExpertExplanation(String explanation) {
        device.setExpertExplanation(explanation);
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
        d.setEntryTime(now);
        d.setIntakeDurationSecs(Math.toIntExact(now.getEpochSecond() - startTime.getEpochSecond()));
        d.setProductionDate(LocalDate.now().minusYears(selectedAge));
        // If the user uses the age categories, the production date is an estimation
        d.setProductionDateIsEstimated(ageSelection == AgeSelection.RADIO);
        if (d.getExpertDecision() != null) {
            d.setExpertReviewTime(now);
        }

        var da = new DeviceAnalysis();
        da.setAnalysisTime(now);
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
            outcome = "device-registration.xhtml?faces-redirect=true";
        } catch (Exception e) {
            FacesUtils.addError("Error saving device registration", e, logger);
        }
        return outcome;
    }

    public void onCapturePictures(CaptureEvent captureEvent) {
        FileDescriptor fd = FileDescriptor.newTempFile("image/jpeg", null);
        fd.setData(captureEvent.getData());
        try {
            fileManager.create(fd);
            device.addImage(fd);
            deviceImages.clear();
            deviceImageFiles.clear();
        } catch (IOException e) {
            FacesUtils.addError("Error saving captures image", e, logger);
        }
    }

    private static final Comparator<FileDescriptor> fileCreateDescComparator
            = Comparator.comparing(
            FileDescriptor::getCreatedAt, (s1, s2) -> {
                return s2.compareTo(s1);
            });

    private static final Comparator<DeviceImage> deviceImageCreateDescComparator
            = Comparator.comparing(
            di -> di.getImage().getCreatedAt(), (s1, s2) -> {
                return s2.compareTo(s1);
            });

    public List<DeviceImage> getDeviceImages() {
        if (deviceImages.isEmpty()) {
            var imgs = device.getImages().stream()
                    .sorted(deviceImageCreateDescComparator)
                    .toList();
            deviceImages.addAll(imgs);
        }
        return deviceImages;
    }

    public List<FileDescriptor> getDeviceImageFiles() {
        if (deviceImageFiles.isEmpty()) {
            var imgs = device.getImages().stream()
                    .filter(deviceImage -> !deviceImage.isRatingPlateImage())
                    .map(DeviceImage::getImage)
                    .sorted(fileCreateDescComparator)
                    .toList();
            deviceImageFiles.addAll(imgs);
        }
        return deviceImageFiles;
    }

    public void deleteImage(FileDescriptor fd) {
        try {
            var dvi = device.getImages().stream().filter(di -> di.getImage() == fd).findFirst();
            if (dvi.isPresent()) {
                var di = dvi.get();
                fileManager.delete(di.getImage());
                di.getDevice().getImages().remove(di);
                deviceImages.clear();
                deviceImageFiles.clear();
            } else {
                logger.warn("Image {} not found in device {}", fd.getId(), device.getId());
            }
        } catch (IOException e) {
            FacesUtils.addError("Error deleting image", e, logger);
        }
    }
}
