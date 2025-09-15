package nl.saxion.e6.dss.domain;

import jakarta.enterprise.inject.Vetoed;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;

import java.io.Serial;
import java.io.Serializable;
import java.time.Instant;

/**
 * Each run of (one of) the model(s) gives a new analysis entry. This structure allows for rerunning experiments.
 */
@Entity
@NamedEntityGraph(
        name = DeviceAnalysis.DEFAULT_GRAPH
)
@Table(name = "device_analysis")
@Vetoed
@SequenceGenerator(name = "device_analysis_sg", sequenceName = "device_analysis_seq", allocationSize = 1, initialValue = 50)
@Cacheable(true)
public class DeviceAnalysis extends AbstractIdentifiable<Long> implements Serializable {
    public static final String DEFAULT_GRAPH = "device-analysis-default-graph";
    @Serial
    private static final long serialVersionUID = 8324712498367613459L;

    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "device_analysis_sg")
    private Long id;

    @NotNull
    @Column(name = "analysis_time")
    private Instant analysisTime;

    @NotNull
    @Enumerated(EnumType.STRING)
    @Column(name = "age_category")
    private AgeCategory ageCategory;

    @NotNull
    @Enumerated(EnumType.STRING)
    @Column(name = "technical_condition")
    private TechnicalCondition technicalCondition;

    @NotNull
    @Enumerated(EnumType.STRING)
    @Column(name = "model_decision")
    private RRRDecision modelDecision;

    @NotNull
    @PositiveOrZero
    @Column(name = "device_fail_during_waranty")
    private double deviceFailDuringWarranty;

    @NotNull
    @PositiveOrZero
    @Column(name = "estimated_quality_good")
    private double estimatedQualityGood;

    @NotNull
    @PositiveOrZero
    @Column(name = "real_technical_age")
    private double realTechnicalAge;

    @NotNull
    @PositiveOrZero
    @Column(name = "saleability")
    private double saleability;

    @NotNull
    @PositiveOrZero
    @Column(name = "spare_parts_quality")
    private double sparePartsQuality;

    @JoinColumn(name = "model_version", foreignKey = @ForeignKey(name = "bcm_model_version_fk"))
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    private ModelVersion modelVersion;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

}