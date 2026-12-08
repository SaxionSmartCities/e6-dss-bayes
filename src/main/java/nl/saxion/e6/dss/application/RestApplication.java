package nl.saxion.e6.dss.application;

import jakarta.annotation.PostConstruct;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.ws.rs.ApplicationPath;
import jakarta.ws.rs.core.Application;
import org.slf4j.Logger;

/**
 * A class extending {@link Application} and annotated with @ApplicationPath is the Jakarta approach
 * to activating JAX-RS.
 *
 * <p>Resources are served relative to the servlet path specified in the {@link ApplicationPath}
 * annotation.
 */
@ApplicationPath("/api/v1")
//@LoginConfig(authMethod = "MP-JWT")
@ApplicationScoped
public class RestApplication extends Application {
    @Inject
    private Logger log;

    @PostConstruct
    public void postConstruct() {
        StringBuilder builder = new StringBuilder();
        builder.append("\n------------------------------------------------");
        builder.append("\nStarting up Decision Support");
        //        builder.append("\n\tVersion:  " + version.getVersionString());
        //        builder.append("\n\tBuilt On: " + version.getVersionDate());
        //        builder.append("\n\tBuild:    " + version.getCommitId());
        builder.append("\n------------------------------------------------");
        log.info(builder.toString());
    }

}
