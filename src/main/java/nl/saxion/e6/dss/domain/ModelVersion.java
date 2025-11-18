package nl.saxion.e6.dss.domain;

import jakarta.enterprise.inject.Vetoed;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.io.Serial;
import java.io.Serializable;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;

/**
 * A model is the collection of the model records that fall in the specified model date, where each table issues
 * exactly one record for any date after the oldest start date of each table.
 *
 * @author Jaap Reitsma
 */
@Entity
@NamedEntityGraph(
        name = ModelVersion.DEFAULT_GRAPH
)
@Table(name = "model_version",
        uniqueConstraints = {
                // The database constraint should ignore the case.
                @UniqueConstraint(name = "cs_model_version_unique", columnNames = {"version_id"})
        })
@Vetoed
@SequenceGenerator(name = "model_version_sg", sequenceName = "model__version_seq", allocationSize = 1, initialValue = 50)
@Cacheable(true)
public class ModelVersion extends AbstractIdentifiable<Long> implements Serializable {
    public static final String DEFAULT_GRAPH = "model-version-default-graph";
    @Serial
    private static final long serialVersionUID = -1470649764284002560L;

    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "model_version_sg")
    private Long id;

    @NotNull
    @Size(max = 256)
    @Column(name = "description")
    private String description;

    @NotNull
    @Size(max = 32)
    @Column(name = "version_id")
    private String versionId;

    @NotNull
    @Column(name = "model_timestamp")
    private Instant modelTimestamp;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getVersionId() {
        return versionId;
    }

    public void setVersionId(String versionId) {
        this.versionId = versionId;
    }

    public Instant getModelTimestamp() {
        return modelTimestamp;
    }

    @Transient
    public LocalDateTime getModelTimestampLocal() {
        if (modelTimestamp == null) {
            return null;
        }
        return modelTimestamp.atZone(ZoneId.systemDefault()).toLocalDateTime();
    }

    public void setModelTimestamp(Instant modelTimestamp) {
        this.modelTimestamp = modelTimestamp;
    }

    public String toString() {
        return String.format("%4s - %s - %s ", versionId, getModelTimestampLocal().format(DateTimeFormatter.ISO_LOCAL_DATE_TIME), description);
    }

    @Override
    public final boolean equals(Object o) {
        if (!(o instanceof ModelVersion that)) {
            return false;
        }
        if (!super.equals(o)) {
            return false;
        }

        return versionId.equals(that.versionId);
    }

    @Override
    public int hashCode() {
        int result = super.hashCode();
        result = 31 * result + versionId.hashCode();
        return result;
    }
}