package nl.saxion.e6.dss.service;

import jakarta.enterprise.concurrent.ManagedScheduledExecutorService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.slf4j.Logger;

import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.util.concurrent.ScheduledFuture;
import java.util.concurrent.TimeUnit;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class FileCleanupSchedulerTest {

    @Mock
    private Logger logger;

    @Mock
    private FileManager fileManager;

    @Mock
    private ManagedScheduledExecutorService scheduler;

    @InjectMocks
    private FileCleanupScheduler cleanupScheduler;

    @BeforeEach
    void setUp() {
        cleanupScheduler.setLogger(logger);
        cleanupScheduler.setFileManager(fileManager);
        cleanupScheduler.setScheduler(scheduler);
    }

    @Test
    @DisplayName("calculateInitialDelaySeconds should correctly compute delay before, at, and after target time")
    void testCalculateInitialDelaySeconds() {
        ZoneId zone = ZoneId.of("Europe/Amsterdam");

        // 1 hour before 19:15 -> 3600 seconds
        ZonedDateTime before = ZonedDateTime.of(2026, 12, 18, 18, 15, 0, 0, zone);
        long delayBefore = FileCleanupScheduler.calculateInitialDelaySeconds(before, 19, 15);
        assertEquals(3600L, delayBefore);

        // Exactly at 19:15 -> 86400 seconds (scheduled for next day)
        ZonedDateTime atTarget = ZonedDateTime.of(2026, 12, 18, 19, 15, 0, 0, zone);
        long delayAtTarget = FileCleanupScheduler.calculateInitialDelaySeconds(atTarget, 19, 15);
        assertEquals(86400L, delayAtTarget);

        // 1 hour after 19:15 -> 86400 - 3600 = 82800 seconds
        ZonedDateTime after = ZonedDateTime.of(2026, 12, 18, 20, 15, 0, 0, zone);
        long delayAfter = FileCleanupScheduler.calculateInitialDelaySeconds(after, 19, 15);
        assertEquals(82800L, delayAfter);
    }

    @Test
    @DisplayName("startSchedule should register task with scheduler at 24-hour fixed rate")
    void testStartSchedule_Success() {
        ScheduledFuture<?> future = mock(ScheduledFuture.class);
        when(scheduler.scheduleAtFixedRate(any(Runnable.class), anyLong(), eq(86400L), eq(TimeUnit.SECONDS)))
                .thenAnswer(inv -> future);

        cleanupScheduler.startSchedule();

        assertSame(future, cleanupScheduler.getScheduledFuture());
        verify(scheduler).scheduleAtFixedRate(any(Runnable.class), anyLong(), eq(86400L), eq(TimeUnit.SECONDS));
    }

    @Test
    @DisplayName("startSchedule should handle null executor service gracefully without exception")
    void testStartSchedule_NullScheduler() {
        cleanupScheduler.setScheduler(null);

        cleanupScheduler.startSchedule();

        assertNull(cleanupScheduler.getScheduledFuture());
        verify(logger).warn(any(String.class));
    }

    @Test
    @DisplayName("startSchedule should not reschedule if task is already running")
    void testStartSchedule_AlreadyScheduled() {
        ScheduledFuture<?> future = mock(ScheduledFuture.class);
        when(future.isCancelled()).thenReturn(false);
        when(scheduler.scheduleAtFixedRate(any(Runnable.class), anyLong(), eq(86400L), eq(TimeUnit.SECONDS)))
                .thenAnswer(inv -> future);

        cleanupScheduler.startSchedule();
        cleanupScheduler.startSchedule();

        verify(scheduler).scheduleAtFixedRate(any(Runnable.class), anyLong(), eq(86400L), eq(TimeUnit.SECONDS));
    }

    @Test
    @DisplayName("runCleanup should invoke fileManager.removeTemporaryFiles")
    void testRunCleanup_DelegatesToFileManager() {
        cleanupScheduler.runCleanup();

        verify(fileManager).removeTemporaryFiles();
    }

    @Test
    @DisplayName("runCleanup should catch and log exception without propagating")
    void testRunCleanup_HandlesExceptionGracefully() {
        doThrow(new RuntimeException("Filesystem failure")).when(fileManager).removeTemporaryFiles();

        cleanupScheduler.runCleanup();

        verify(fileManager).removeTemporaryFiles();
        verify(logger).error(eq("Error during scheduled cleanup of temporary files"), any(Throwable.class));
    }

    @Test
    @DisplayName("stopSchedule should cancel active future")
    void testStopSchedule_CancelsFuture() {
        ScheduledFuture<?> future = mock(ScheduledFuture.class);
        when(future.isCancelled()).thenReturn(false);
        when(scheduler.scheduleAtFixedRate(any(Runnable.class), anyLong(), eq(86400L), eq(TimeUnit.SECONDS)))
                .thenAnswer(inv -> future);

        cleanupScheduler.startSchedule();
        cleanupScheduler.stopSchedule();

        verify(future).cancel(false);
        assertNull(cleanupScheduler.getScheduledFuture());
    }

    @Test
    @DisplayName("stopSchedule should do nothing if no future is active")
    void testStopSchedule_NoActiveTask() {
        cleanupScheduler.stopSchedule();

        assertNull(cleanupScheduler.getScheduledFuture());
    }
}
