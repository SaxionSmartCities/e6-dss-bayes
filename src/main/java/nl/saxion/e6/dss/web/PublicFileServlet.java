package nl.saxion.e6.dss.web;

import jakarta.inject.Inject;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import org.eclipse.microprofile.config.inject.ConfigProperty;
import org.omnifaces.servlet.FileServlet;
import org.slf4j.Logger;

import java.io.File;
import java.io.Serial;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;

/**
 * Servlet for public file retrieval. Based on OmniFaces for support of ETag and If-Modified-Since.
 * This servlet is used only for file retrieval in the development environment.
 * Apache web server publishes the static files in production mode.
 */

@WebServlet(name = "PublicFileServlet", urlPatterns = "/files/*")
public class PublicFileServlet extends FileServlet {
    @Serial
    private static final long serialVersionUID = -876418672648761860L;

    @Inject
    private Logger logger;
    private File folder;

    // Root of the file library
    @Inject
    @ConfigProperty(name = "nl.saxion.e6.dss.fileStorageRoot")
    private String rootFolder;

    @Override
    public void init() throws ServletException {
        folder = new File(rootFolder);
    }

    @Override
    protected File getFile(HttpServletRequest request) {
        String pathInfo = request.getPathInfo();

        if (pathInfo == null || pathInfo.isEmpty() || "/".equals(pathInfo)) {
            throw new IllegalArgumentException();
        }

        return new File(folder, URLDecoder.decode(pathInfo, StandardCharsets.UTF_8));
    }


}