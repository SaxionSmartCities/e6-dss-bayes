package nl.saxion.e6.dss.web;

import jakarta.annotation.PostConstruct;
import jakarta.faces.view.ViewScoped;
import jakarta.inject.Inject;
import jakarta.inject.Named;
import nl.saxion.e6.dss.domain.Device;
import nl.saxion.e6.dss.filter.Cursor;
import nl.saxion.e6.dss.filter.DeviceFilter;
import nl.saxion.e6.dss.filter.SortDirection;
import nl.saxion.e6.dss.service.DeviceService;
import nl.saxion.e6.dss.service.FileManager;
import nl.saxion.e6.dss.web.common.BackingBean;
import nl.saxion.e6.dss.web.util.FacesUtils;
import org.apache.commons.csv.CSVFormat;
import org.apache.commons.csv.CSVPrinter;
import org.omnifaces.util.Faces;
import org.slf4j.Logger;

import java.io.*;
import java.nio.file.Files;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Map;
import java.util.zip.ZipEntry;
import java.util.zip.ZipOutputStream;


/**
 * JSF bean for the brand editing.
 *
 * @author Jaap Reitsma
 *
 */
@Named
@ViewScoped
//@Logging
public class ExportBacking extends BackingBean implements Serializable {
    @Serial
    private static final long serialVersionUID = -7472396098132028110L;
    @Inject
    private Logger logger;
    @Inject
    private DeviceService deviceService;
    @Inject
    private FileManager fileManager;
    private List<LocalDate> range;
    private final static Map<String, String> MimeToExtensionMap = Map.of(
            "image/gif", "gif",
            "image/jpeg", "jpg",
            "image/png", "png"
    );
    private File exportFile;

    public ExportBacking() {
    }

    @PostConstruct
    public void init() {
    }

    public List<LocalDate> getRange() {
        return range;
    }

    public void setRange(List<LocalDate> range) {
        this.range = range;
    }

    public boolean isRangeEmpty() {
        return range == null || range.isEmpty();
    }

    private String skipNull(Object s) {
        return s == null ? "" : s.toString();
    }

    private String formatDateTime(LocalDateTime ldt) {
        if (ldt == null) {
            return "";
        }
        return ldt.withNano(0).format(DateTimeFormatter.ISO_LOCAL_DATE_TIME);
    }

    private File createCSV(List<Device> devices) throws IOException {
        File csv = File.createTempFile("dvs", ".csv");
        try (CSVPrinter printer = new CSVPrinter(new FileWriter(csv), CSVFormat.EXCEL)) {
            printer.printRecord("Id", "TrackerId", "Brand", "Reputation", "ModelType", "SerialNr", "Category",
                    "DeviceType", "AgeCategory", "Age", "ProductionDate", "ProductionDateEstimated", "EntryTimeLocal",
                    "IntakeDurationSecs", "VisualCondition", "UsageIntensity", "ExpertReviewTime", "ExpertDecision", "ExpertExplanation");
            for (var dv : devices) {
                printer.printRecord(
                        dv.getId(),
                        dv.getTrackerId(),
                        dv.getBrand().getDisplayName(),
                        dv.getBrandCategory().name(),
                        skipNull(dv.getModelType()),
                        skipNull(dv.getSerialNr()),
                        dv.getCategory() == null ? "" : dv.getCategory().getDisplayName(),
                        dv.getDeviceType() == null ? "" : dv.getDeviceType().getDisplayName(),
                        skipNull(dv.getAgeCategory()),
                        skipNull(dv.getAge()),
                        skipNull(dv.getProductionDate()),
                        skipNull(dv.isProductionDateIsEstimated()),
                        formatDateTime(dv.getEntryTimeLocal()),
                        skipNull(dv.getIntakeDurationSecs()),
                        skipNull(dv.getVisualCondition()),
                        skipNull(dv.getUsageIntensity()),
                        formatDateTime(dv.getExpertReviewTimeLocal()),
                        skipNull(dv.getExpertDecision()),
                        skipNull(dv.getExpertExplanation())
                );
            }
        }
        return csv;
    }


    public void export() {
        var filter = new DeviceFilter(SortDirection.DESC);
        if (!isRangeEmpty()) {
            if (!range.isEmpty()) {
                var start = range.getFirst();
                filter.setSince(start.atStartOfDay());
            }
            if (range.size() >= 2) {
                var end = range.get(1).plusDays(1);
                filter.setUntil(end.atStartOfDay());
            }
        }
        var cursor = new Cursor(10000, 0);
        var devices = deviceService.listDevices(Device.FULL_GRAPH, filter, cursor).getData();
        try {
            // Create a CSV file with all attributes
            exportFile = File.createTempFile("dvs", ".zip");
            try (FileOutputStream fos = new FileOutputStream(exportFile)) {
                ZipOutputStream zipOut = new ZipOutputStream(fos);
                logger.debug("Exporting {} devices to {}", devices.size(), exportFile.getAbsolutePath());
                File csv = createCSV(devices);
                ZipEntry zipCvsEntry = new ZipEntry("devices.csv");
                zipOut.putNextEntry(zipCvsEntry);
                var csvBytes = Files.readAllBytes(csv.toPath());
                zipOut.write(csvBytes, 0, csvBytes.length);
                for (var device : devices) {
                    for (var di : device.getImages()) {
                        var name = String.format("%s/%s%s.%s",
                                device.getTrackerId(),
                                di.getImage().getId(),
                                di.isRatingPlateImage() ? "-rating" : "",
                                MimeToExtensionMap.get(di.getImage().getMimeType()));
                        ZipEntry zipEntry = new ZipEntry(name);
                        zipOut.putNextEntry(zipEntry);
                        byte[] content = fileManager.getContent(di.getImage());
                        zipOut.write(content, 0, content.length);
                    }
                }
                zipOut.close();
            }
        } catch (Exception e) {
            FacesUtils.addError("Error export devices", e, logger);
        }
    }

    public void download() {
        try {
            Faces.sendFile(exportFile, true);
            Files.deleteIfExists(exportFile.toPath());
        } catch (IOException e) {
            FacesUtils.addError("Error downloading zip file", e, logger);
        }
    }
}