package nl.saxion.e6.dss.web;

import jakarta.faces.view.ViewScoped;
import jakarta.inject.Inject;
import jakarta.inject.Named;
import nl.saxion.e6.dss.domain.FileDescriptor;
import nl.saxion.e6.dss.service.FileManager;
import org.eclipse.microprofile.config.inject.ConfigProperty;
import org.slf4j.Logger;

import java.io.Serial;
import java.io.Serializable;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;
import java.util.regex.Pattern;

/**
 * JSF bean used for the file selection dialog.
 *
 * @author jaap reitsma
 *
 */
@Named
@ViewScoped
//@Logging
public class FileDescriptorBacking implements Serializable {
    @Serial
    private static final long serialVersionUID = 5541482725125060140L;
    @Inject
    private Logger logger;

    private static final Pattern absUrlPattern = Pattern.compile("^\\w+://.*");

    // Base url to access the files in the asset library
    @Inject
    @ConfigProperty(name = "nl.saxion.e6.dss.files-url")
    private String fileAccessPrefixUrl;

    @Inject
    private FileManager fileManager;

    /**
     * Cache the legacy image translations.
     */
    private final Map<String, String> legacyImageCache = new HashMap<>();

    public FileDescriptorBacking() {

    }

    /**
     * Constructor for unit testing only.
     *
     * @param accessPrefix
     */
    FileDescriptorBacking(String accessPrefix) {
        this.fileAccessPrefixUrl = accessPrefix;
    }

    /**
     * Converts the file path to an asset into a relative url or leave as is if it is already an url. The path is
     * assumed to be encoded already.
     * If the relative path contains a '/' then the new file storage is used, otherwise the old image servlet.
     * Empty paths, null paths and absolute paths are not altered.
     *
     * @param resourcePath the path to the resource, url-encoded.
     * @return An absolute url or an relative url to the image database (obsoleted) of to the file store.
     */
    public String createUrl(String resourcePath) {
        String result;
        if (resourcePath == null) {
            result = null;
        } else if (resourcePath.trim().isEmpty()) {
            result = "";
        } else if (absUrlPattern.matcher(resourcePath).matches()) {
            result = resourcePath;
        } else if (resourcePath.contains("/")) {
            result = fileAccessPrefixUrl + resourcePath;
        } else {
            // Fix legacy image paths. Use a cache because this method is used multiple times.
            result = legacyImageCache.get(resourcePath);
            if (result == null) {
                String filename = URLDecoder.decode(resourcePath, StandardCharsets.UTF_8);
                FileDescriptor fd = fileManager.findByFilename(filename);
                if (fd != null) {
                    result = fileAccessPrefixUrl + fd.getResource();
                }
                legacyImageCache.put(resourcePath, result);
            }
        }
        return result;
    }

    public String createUrl(String resourcePath, String contextPath) {
        String url = createUrl(resourcePath);
        String result;
        if (url == null || url.isEmpty() || absUrlPattern.matcher(url).matches()) {
            result = url;
        } else {
            result = contextPath + url;
        }
        return result;
    }

    public String createUrl(FileDescriptor fd) {
        String result = null;
        if (fd != null) {
            result = fileAccessPrefixUrl + fd.getResource();
        }
        return result;
    }

    public String getFileAccessPrefixUrl() {
        return fileAccessPrefixUrl;
    }

}
