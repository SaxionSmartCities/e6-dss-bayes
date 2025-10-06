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

    //    @NotNull
    @Size(max = 64)
    @Column(name = "external_id")
    private String externalId;

    //    @NotNull
    @Size(max = 32)
    @Column(name = "model_type")
    private String modelType;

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

    @Column(name = "expert_review_time")
    private Instant expertReviewTime;

    /**
     * The explanation of the expert.
     */
    @Size(max = 256)
    @Column(name = "expert_explanation")
    private String expertExplanation;

    @Enumerated(EnumType.STRING)
    @Column(name = "expert_decision")
    private RRRDecision expertDecision;

    @JoinColumn(name = "brand", foreignKey = @ForeignKey(name = "device_brand_fk"))
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    private Brand brand;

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

    public String getExternalId() {
        return externalId;
    }

    public void setExternalId(String externalId) {
        this.externalId = externalId;
    }

    public String getModelType() {
        return modelType;
    }

    public void setModelType(String modelType) {
        this.modelType = modelType;
    }

    public String getNotes() {
        return notes;
    }

    public void setNotes(String notes) {
        this.notes = notes;
    }

    public Instant getEntryTime() {
        return entryTime;
    }

    public void setEntryTime(Instant entryTime) {
        this.entryTime = entryTime;
    }

    public Integer getIntakeDurationSecs() {
        return intakeDurationSecs;
    }

    public void setIntakeDurationSecs(Integer intakeDurationSecs) {
        this.intakeDurationSecs = intakeDurationSecs;
    }

    public LocalDate getProductionDate() {
        return productionDate;
    }

    public void setProductionDate(LocalDate productionDate) {
        this.productionDate = productionDate;
    }

    public boolean isProductionDateIsEstimated() {
        return productionDateIsEstimated;
    }

    public void setProductionDateIsEstimated(boolean productionDateIsEstimated) {
        this.productionDateIsEstimated = productionDateIsEstimated;
    }

    public UsageIntensity getUsageIntensity() {
        return usageIntensity;
    }

    public void setUsageIntensity(UsageIntensity usageIntensity) {
        this.usageIntensity = usageIntensity;
    }

    public VisualCondition getVisualCondition() {
        return visualCondition;
    }

    public void setVisualCondition(VisualCondition visualCondition) {
        this.visualCondition = visualCondition;
    }

    public Instant getExpertReviewTime() {
        return expertReviewTime;
    }

    public void setExpertReviewTime(Instant expertReviewTime) {
        this.expertReviewTime = expertReviewTime;
    }

    public String getExpertExplanation() {
        return expertExplanation;
    }

    public void setExpertExplanation(String expertExplanation) {
        this.expertExplanation = expertExplanation;
    }

    public RRRDecision getExpertDecision() {
        return expertDecision;
    }

    public void setExpertDecision(RRRDecision expertDecision) {
        this.expertDecision = expertDecision;
    }

    public Brand getBrand() {
        return brand;
    }

    public void setBrand(Brand brand) {
        this.brand = brand;
    }

    public DeviceCategory getCategory() {
        return category;
    }

    public void setCategory(DeviceCategory category) {
        this.category = category;
    }
}