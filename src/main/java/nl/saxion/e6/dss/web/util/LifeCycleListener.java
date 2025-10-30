package nl.saxion.e6.dss.web.util;

import jakarta.faces.event.PhaseEvent;
import jakarta.faces.event.PhaseId;
import jakarta.faces.event.PhaseListener;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.Serial;

public class LifeCycleListener implements PhaseListener {
    @Serial
    private static final long serialVersionUID = -4494936333378505922L;
    private static final Logger logger = LoggerFactory.getLogger(LifeCycleListener.class);

    public PhaseId getPhaseId() {
        return PhaseId.ANY_PHASE;
    }

    public void beforePhase(PhaseEvent event) {
        logger.debug("START PHASE {}", event.getPhaseId());
    }

    public void afterPhase(PhaseEvent event) {
        logger.debug("END PHASE {}", event.getPhaseId());
    }

}