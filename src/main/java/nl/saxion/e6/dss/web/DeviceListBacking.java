package nl.saxion.e6.dss.web;

import jakarta.faces.model.SelectItem;
import jakarta.faces.view.ViewScoped;
import jakarta.inject.Inject;
import jakarta.inject.Named;
import nl.saxion.e6.dss.domain.*;
import nl.saxion.e6.dss.filter.Cursor;
import nl.saxion.e6.dss.filter.DeviceAnalysisFilter;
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
public class DeviceListBacking extends BackingBean implements Serializable {
    @Serial
    private static final long serialVersionUID = -6705948150814709606L;

    @Inject
    private Logger logger;

    @Inject
    private DeviceService deviceService;

    private final List<SelectItem> ageCategories = new ArrayList<>();
    private final List<SelectItem> brandCategories = new ArrayList<>();
    private final List<SelectItem> visualConditions = new ArrayList<>();
    private final List<SelectItem> usageIntensities = new ArrayList<>();
    private final List<SelectItem> decisions = new ArrayList<>();
    private final List<SelectItem> technicalConditions = new ArrayList<>();
    private final List<Device> devices = new ArrayList<>();
    private final List<DeviceAnalysis> latestAnalysisList = new ArrayList<>();
    private ModelVersion selectedModelVersion;

    public DeviceListBacking() {
        Arrays.stream(AgeCategory.values()).forEach((bc) ->
                ageCategories.add(new SelectItem(bc, FacesUtils.findLabel("msg", bc.name())))
        );
        Arrays.stream(BrandCategory.values()).forEach((bc) ->
                brandCategories.add(new SelectItem(bc, FacesUtils.findLabel("msg", bc.name())))
        );
        Arrays.stream(VisualCondition.values()).forEach((vc) ->
                visualConditions.add(new SelectItem(vc, FacesUtils.findLabel("msg", vc.name())))
        );

        Arrays.stream(UsageIntensity.values()).forEach((ui) ->
                usageIntensities.add(new SelectItem(ui, FacesUtils.findLabel("msg", ui.name())))
        );

        Arrays.stream(RRRDecision.values()).forEach((dc) ->
                decisions.add(new SelectItem(dc, FacesUtils.findLabel("msg", dc.name())))
        );
        Arrays.stream(TechnicalCondition.values()).forEach((dc) ->
                technicalConditions.add(new SelectItem(dc, FacesUtils.findLabel("msg", dc.name())))
        );
    }

    public List<DeviceAnalysis> getDeviceAnalysisList() {
        if (latestAnalysisList.isEmpty()) {
            var filter = new DeviceAnalysisFilter(SortDirection.DESC);
            selectedModelVersion = deviceService.findLatestModelVersion();
            filter.setVersion(selectedModelVersion);
            var cursor = new Cursor(10000, 0);
            latestAnalysisList.addAll(deviceService.getDeviceAnalysisList(DeviceAnalysis.DEVICE_GRAPH, filter, cursor).getData());
        }
        return latestAnalysisList;
    }

    public List<SelectItem> getAgeCategories() {
        return ageCategories;
    }

    public List<SelectItem> getBrandCategories() {
        return brandCategories;
    }

    public List<SelectItem> getVisualConditions() {
        return visualConditions;
    }

    public List<SelectItem> getUsageIntensities() {
        return usageIntensities;
    }

    public List<SelectItem> getDecisions() {
        return decisions;
    }

    public List<SelectItem> getTechnicalConditions() {
        return technicalConditions;
    }

    public ModelVersion getSelectedModelVersion() {
        return selectedModelVersion;
    }

    public void setSelectedModelVersion(ModelVersion selectedModelVersion) {
        this.selectedModelVersion = selectedModelVersion;
    }
}