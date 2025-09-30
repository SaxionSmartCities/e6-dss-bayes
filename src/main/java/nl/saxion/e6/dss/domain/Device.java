package nl.saxion.e6.dss.domain;

import jakarta.enterprise.inject.Vetoed;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

import java.io.Serial;
import java.io.Serializable;
import java.time.Instant;
import java.time.LocalDate;

/**
 * A real device with information about the device and an estimation of three
 * parameters age, visual condition and the intensity of the usage of the device.
 *
 * @author Jaap Reitsma
 */
@Entity
@NamedEntityGraph(
        name = Device.DEFAULT_GRAPH
)
@Table(name = "device",
        uniqueConstraints = {
                // The database constraint should ignore the case.
                @UniqueConstraint(name = "cs_external_id_unique", columnNames = {"external_id"})
        })
@Vetoed
@SequenceGenerator(name = "device_sg", sequenceName = "device_seq", allocationSize = 1, initialValue = 50)
@Cacheable(true)
public class Device extends AbstractIdentifiable<Long> implements Serializable {
    public static final String DEFAULT_GRAPH = "device-default-graph";
    @Serial
    private static final long serialVersionUID = 4727835675509500583L;

    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "device_sg")
    private Long id;

    @NotNull
    @Size(max = 64)
    @Column(name = "external_id")
    private String externalId;

    @NotNull
    @Size(max = 32)
    @Column(name = "model_type")
    private String modelType;

    @NotNull
    @Size(max = 1024)
    @Column(name = "notes")
    private String notes;

    @NotNull
    @Column(name = "entry_time")
    private Instant entryTime;

    @Positive
    @Column(name = "intake_duration_secs")
    private Integer intakeDurationSecs;

    @Column(name = "production_date")
    private LocalDate productionDate;

    @Column(name = "production_date_estimated")
    private boolean productionDateIsEstimated;

    @Enumerated(EnumType.STRING)
    @Column(name = "usage_intensity", length = 16)
    private UsageIntensity usageIntensity;

    @Enumerated(EnumType.STRING)
    @Column(name = "visual_condition", length = 16)
    private VisualCondition visualCondition;

    @NotNull
    @Column(name = "expert_review_time")
    private Instant expertReviewTime;

    /**
     * The explanation of the expert.
     */
    @NotNull
    @Size(max = 256)
    @Column(name = "expert_explanation")
    private String expertExplanation;

    @NotNull
    @Enumerated(EnumType.STRING)
    @Column(name = "expert_decision")
    private RRRDecision expertDecision;


    @JoinColumn(name = "brand", foreignKey = @ForeignKey(name = "device_brand_fk"))
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    private Brand brand;

    @Size(max = 64)
    @JoinColumn(name = "category", foreignKey = @ForeignKey(name = "device_category_fk"))
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    public DeviceCategory category;

//    @JoinColumn(name = "category", foreignKey = @ForeignKey(name = "device_category_fk"))
//    @ManyToOne(fetch = FetchType.LAZY, optional = false)
//    public DeviceMedia m_DeviceMedia;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

}