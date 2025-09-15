package nl.saxion.e6.dss.domain;

import jakarta.persistence.Column;
import jakarta.persistence.MappedSuperclass;
import jakarta.validation.constraints.NotNull;

import java.io.Serializable;
import java.time.Instant;

/**
 * Address structure applied by the Dutch BAG.
 *
 * @author Jaap Reitsma
 * @version 1.0
 */

@MappedSuperclass
public abstract class ModelPeriod<T extends Serializable> extends AbstractIdentifiable<T> {

    @NotNull
    @Column(name = "start_time")
    private Instant startTime;

    @Column(name = "end_time")
    private Instant endTime;

    public Instant getStartTime() {
        return startTime;
    }

    public void setStartTime(Instant startTime) {
        this.startTime = startTime;
    }

    public Instant getEndTime() {
        return endTime;
    }

    public void setEndTime(Instant endTime) {
        this.endTime = endTime;
    }

}