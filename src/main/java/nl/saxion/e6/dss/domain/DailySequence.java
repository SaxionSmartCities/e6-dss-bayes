package nl.saxion.e6.dss.domain;

import jakarta.enterprise.inject.Vetoed;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;

import java.util.Objects;

/**
 * Custorm sequence for generating daily sequences of the form YYDDD-NNNNN, e.g., 25365-01234.
 * Intended for use with a QR code.
 */
@Entity
@Table(name = "daily_sequence")
@Vetoed
@Cacheable(true)
public class DailySequence {
    @Id
    @Column(name = "date_prefix", nullable = false, length = 5)
    private String datePrefix;

    @NotNull
    @Column(name = "counter", nullable = false)
    private int counter;

    public DailySequence() {
    }

    public DailySequence(String datePrefix, Integer counter) {
        this.datePrefix = datePrefix;
        this.counter = counter;
    }

    public String getDatePrefix() {
        return datePrefix;
    }

    public void setDatePrefix(String datePrefix) {
        this.datePrefix = datePrefix;
    }

    public int getCounter() {
        return counter;
    }

    public void setCounter(int counter) {
        this.counter = counter;
    }

    @Override
    public final boolean equals(Object o) {
        if (!(o instanceof DailySequence that)) {
            return false;
        }
        return counter == that.counter && Objects.equals(datePrefix, that.datePrefix);
    }

    @Override
    public int hashCode() {
        int result = Objects.hashCode(datePrefix);
        result = 31 * result + counter;
        return result;
    }

    @Override
    public String toString() {
        return String.format("%s-%04d", datePrefix, counter);
    }
}
