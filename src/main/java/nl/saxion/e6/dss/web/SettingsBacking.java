package nl.saxion.e6.dss.web;

import jakarta.enterprise.context.SessionScoped;
import jakarta.enterprise.event.Event;
import jakarta.faces.context.FacesContext;
import jakarta.inject.Inject;
import jakarta.inject.Named;
import nl.saxion.e6.dss.annotation.EuCategorization;
import nl.saxion.e6.dss.domain.ModelParameterSet;
import nl.saxion.e6.dss.domain.ModelVersion;
import nl.saxion.e6.dss.service.DeviceService;
import org.omnifaces.util.Messages;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.Serial;
import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;


/**
 * Backing bean for session settings.
 *
 * @author Jaap Reitsma
 *
 */
@Named
@SessionScoped
//@Logging
public class SettingsBacking implements Serializable {
    @Serial
    private static final long serialVersionUID = -4984995751347339054L;

    private static final Logger logger = LoggerFactory.getLogger(SettingsBacking.class);

    @Inject
    private DeviceService deviceService;

    @Inject
    @EuCategorization
    private Event<String> categorizationEvent;

    private ModelParameterSet modelParameterSet;

    private boolean showDetails = false;
    private boolean eu10CategorisationPreferred = true;
    private boolean standardCategoriesOnly = true;
    private final List<String> euCategories = new ArrayList<>();
    private boolean alsoReviewer = false;
    private boolean supportSparePartsHarvesting = true;
    private ModelVersion selectedModelVersion;
    private String photoCamDevice;

    public SettingsBacking() {
    }

    public List<String> getEuCategories() {
        if (euCategories.isEmpty()) {
            euCategories.addAll(deviceService.listEuCategories(isEu10CategorisationPreferred(), isStandardCategoriesOnly()));
        }
        return euCategories;
    }

    public boolean isShowDetails() {
        return showDetails;
    }

    public void setShowDetails(boolean showDetails) {
        this.showDetails = showDetails;
    }

    public boolean isEu10CategorisationPreferred() {
        return eu10CategorisationPreferred;
    }

    public void setEu10CategorisationPreferred(boolean eu10CategorisationPreferred) {
        this.eu10CategorisationPreferred = eu10CategorisationPreferred;
        euCategories.clear();
        categorizationEvent.fire(eu10CategorisationPreferred ? "eu10" : "eu6");
    }

    public boolean isStandardCategoriesOnly() {
        return standardCategoriesOnly;
    }

    public void setStandardCategoriesOnly(boolean standardCategoriesOnly) {
        this.standardCategoriesOnly = standardCategoriesOnly;
        euCategories.clear();
        categorizationEvent.fire(eu10CategorisationPreferred ? "eu10" : "eu6");
    }

    public boolean isAlsoReviewer() {
        return alsoReviewer;
    }

    public void setAlsoReviewer(boolean alsoReviewer) {
        this.alsoReviewer = alsoReviewer;
    }

    public ModelParameterSet getModelParameterSet() {
        if (modelParameterSet == null) {
            modelParameterSet = deviceService.findLatestModelParameterSet();
        }
        return modelParameterSet;
    }

    public boolean isSupportSparePartsHarvesting() {
        return supportSparePartsHarvesting;
    }

    public void setSupportSparePartsHarvesting(boolean supportSparePartsHarvesting) {
        this.supportSparePartsHarvesting = supportSparePartsHarvesting;
    }

    public ModelVersion getSelectedModelVersion() {
        return selectedModelVersion;
    }

    public void setSelectedModelVersion(ModelVersion selectedModelVersion) {
        this.selectedModelVersion = selectedModelVersion;
    }

    public String getPhotoCamDevice() {
        return photoCamDevice;
    }

    public void setPhotoCamDevice(String photoCamDevice) {
        this.photoCamDevice = photoCamDevice;
    }

    public void savePhotoCamDevice() {
        String device = FacesContext.getCurrentInstance().getExternalContext().getRequestParameterMap().get("photoCamDevice");
        String label = FacesContext.getCurrentInstance().getExternalContext().getRequestParameterMap().get("photoCamLabel");
        setPhotoCamDevice(device);
        Messages.addInfo(null, "Active camera: " + label);
    }
}