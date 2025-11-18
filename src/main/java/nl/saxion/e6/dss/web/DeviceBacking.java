package nl.saxion.e6.dss.web;

import jakarta.annotation.PostConstruct;
import jakarta.enterprise.context.RequestScoped;
import jakarta.faces.model.SelectItem;
import jakarta.inject.Inject;
import jakarta.inject.Named;
import nl.saxion.e6.dss.domain.*;
import nl.saxion.e6.dss.service.DeviceService;
import nl.saxion.e6.dss.web.common.BackingBean;
import org.omnifaces.util.Faces;
import org.primefaces.event.SelectEvent;
import org.primefaces.model.ResponsiveOption;

import java.io.Serial;
import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

/**
 * JSF bean for device editing
 *
 * @author Jaap Reitsma
 *
 */
@Named
@RequestScoped
//@Logging
public class DeviceBacking extends BackingBean implements Serializable {
    @Serial
    private static final long serialVersionUID = -1L;

    @Inject
    private DeviceService deviceService;
    @Inject
    private SettingsBacking settingsBacking;

    private Long deviceId;    // The device primary key

    /**
     * Device under edit.
     */
    private Device device;
    //    private List<FileDescriptor> deviceImages = null;
    private final List<ResponsiveOption> responsiveOptions;
    private final List<SelectItem> modelVersions = new ArrayList<>();
    private DeviceAnalysis analysis;
    private DeviceCategoryModel deviceCategoryModel;
    private BrandCategoryModel brandCategoryModel;
    private ModelParameterSet modelParameterSet;


    public DeviceBacking() {
        responsiveOptions = new ArrayList<>();
        responsiveOptions.add(new ResponsiveOption("101rem", 5, 1));
        responsiveOptions.add(new ResponsiveOption("89rem", 4, 1));
        responsiveOptions.add(new ResponsiveOption("76rem", 3, 1));
        responsiveOptions.add(new ResponsiveOption("63rem", 2, 1));
        responsiveOptions.add(new ResponsiveOption("50rem", 1, 1));
    }

    @PostConstruct
    public void init() {
    }

    public Long getDeviceId() {
        return this.deviceId;
    }

    public void setDeviceId(Long deviceId) {
        // Not sure why but with the account dialog JSF wants to update view parameter too, but there is none available!
        // Trick: Only allow to set the view parameters in the initial call, not in the postback.
        if (!Faces.isPostback()) {
            this.deviceId = deviceId;
        }
    }

//    public List<FileDescriptor> getImages() {
//        if (deviceImages == null && device != null) {
//            deviceImages = new ArrayList<>(deviceManager.listImagesForDevice(device));
//        }
//        return deviceImages;
//    }

    public Device getDevice() {
        return this.device;
    }

    public void retrieveDevice() {
        if (this.deviceId != null) {
            this.device = deviceService.findDevice(this.deviceId, Device.FULL_GRAPH)
                    .orElseThrow(() -> new IllegalArgumentException("No such device: " + this.deviceId));
            var mvs = deviceService.listModelVersionsByDevice(this.device);
            modelVersions.clear();
            mvs.forEach((mv) -> modelVersions.add(new SelectItem(mv, mv.toString())));
            if (!mvs.contains(settingsBacking.getSelectedModelVersion())) {
                updateModelVersion(mvs.getFirst());
            } else {
                updateModelVersion(settingsBacking.getSelectedModelVersion());
            }
        } else {
            this.device = new Device();
        }
    }

    public List<ResponsiveOption> getResponsiveOptions() {
        return responsiveOptions;
    }

    public List<SelectItem> getModelVersions() {
        return modelVersions;
    }

    private void updateModelVersion(ModelVersion mv) {
        settingsBacking.setSelectedModelVersion(mv);
        this.analysis = deviceService.findDeviceAnalysisByDeviceAndVersion(this.device, mv);
        deviceCategoryModel = deviceService.findModelByDeviceCategoryAndVersion(this.device.getCategory(), mv);
        brandCategoryModel = deviceService.findModelByBrandCategoryAndVersion(this.device.getBrandCategory(), mv);
        modelParameterSet = deviceService.findModelParameterSetByVersion(mv);
    }

    public void handleSelectModelVersion(SelectEvent<ModelVersion> event) {
        updateModelVersion(event.getObject());
    }

    public DeviceAnalysis getAnalysis() {
        return analysis;
    }

    public DeviceCategoryModel getDeviceCategoryModel() {
        return deviceCategoryModel;
    }

    public BrandCategoryModel getBrandCategoryModel() {
        return brandCategoryModel;
    }

    public ModelParameterSet getModelParameterSet() {
        return modelParameterSet;
    }

    public double getEstimatedLifespan() {
        return deviceCategoryModel.getWeibullScale() * brandCategoryModel.getWeibullScaleFactor();
    }

    public double getEstimatedRemainingLife() {
        var rl = (1 - analysis.getRealTechnicalAgeMean()) * getEstimatedLifespan();
        return Math.max(rl, 0);
    }

}