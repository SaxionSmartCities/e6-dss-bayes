package nl.saxion.e6.dss.service;

import jakarta.annotation.PreDestroy;
import jakarta.annotation.Resource;
import jakarta.enterprise.concurrent.ManagedScheduledExecutorService;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.enterprise.context.Initialized;
import jakarta.enterprise.event.Observes;
import jakarta.inject.Inject;
import org.slf4j.Logger;

import java.time.Duration;
import java.time.ZonedDateTime;
import java.util.concurrent.ScheduledFuture;
import java.util.concurrent.TimeUnit;

/**
 * Application-scoped scheduler replacing EJB timer for cleaning up temporary files.
 * Uses WildFly's ManagedScheduledExecutorService.
 *
 * @author Jaap Reitsma
 */
@ApplicationScoped
public class FileCleanupScheduler {

    public static final int CLEANUP_HOUR = 19;
    public static final int CLEANUP_MINUTE = 15;

    @Inject
    private Logger logger;

    @Inject
    private FileManager fileManager;

    @Resource(lookup = "java:comp/DefaultManagedScheduledExecutorService")
    private ManagedScheduledExecutorService scheduler;

    private ScheduledFuture<?> scheduledFuture;

    public void init(@Observes @Initialized(ApplicationScoped.class) Object init) {
        startSchedule();
    }

    public synchronized void startSchedule() {
        if (scheduler == null) {
            if (logger != null) {
                logger.warn("ManagedScheduledExecutorService not available; temp file cleanup scheduler not started.");
            }
            return;
        }
        if (scheduledFuture != null && !scheduledFuture.isCancelled()) {
            return;
        }

        long initialDelaySeconds = calculateInitialDelaySeconds(ZonedDateTime.now(), CLEANUP_HOUR, CLEANUP_MINUTE);
        long periodSeconds = TimeUnit.DAYS.toSeconds(1);

        if (logger != null) {
            logger.info("Scheduling temporary file cleanup at {}:{} daily (initial delay: {} seconds)",
                    CLEANUP_HOUR, CLEANUP_MINUTE, initialDelaySeconds);
        }

        scheduledFuture = scheduler.scheduleAtFixedRate(
                this::runCleanup,
                initialDelaySeconds,
                periodSeconds,
                TimeUnit.SECONDS
        );
    }

    public void runCleanup() {
        if (logger != null) {
            logger.info("Starting scheduled cleanup of temporary files...");
        }
        try {
            fileManager.removeTemporaryFiles();
            if (logger != null) {
                logger.info("Scheduled cleanup of temporary files completed.");
            }
        } catch (Throwable t) {
            if (logger != null) {
                logger.error("Error during scheduled cleanup of temporary files", t);
            }
        }
    }

    @PreDestroy
    public synchronized void stopSchedule() {
        if (scheduledFuture != null && !scheduledFuture.isCancelled()) {
            if (logger != null) {
                logger.info("Cancelling temporary file cleanup scheduler task.");
            }
            scheduledFuture.cancel(false);
            scheduledFuture = null;
        }
    }

    public static long calculateInitialDelaySeconds(ZonedDateTime now, int targetHour, int targetMinute) {
        ZonedDateTime nextRun = now.withHour(targetHour).withMinute(targetMinute).withSecond(0).withNano(0);
        if (!now.isBefore(nextRun)) {
            nextRun = nextRun.plusDays(1);
        }
        return Duration.between(now, nextRun).toSeconds();
    }

    public ScheduledFuture<?> getScheduledFuture() {
        return scheduledFuture;
    }

    public void setScheduler(ManagedScheduledExecutorService scheduler) {
        this.scheduler = scheduler;
    }

    public void setFileManager(FileManager fileManager) {
        this.fileManager = fileManager;
    }

    public void setLogger(Logger logger) {
        this.logger = logger;
    }
}
