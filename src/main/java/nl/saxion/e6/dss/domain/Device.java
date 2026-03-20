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
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.HashSet;
import java.util.Set;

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
@NamedEntityGraph(
        name = Device.DEVICE_LIST,
        attributeNodes = {
                @NamedAttributeNode(value = "brand"),
                @NamedAttributeNode(value = "category"),
                @NamedAttributeNode(value = "createdBy"),
                @NamedAttributeNode(value = "deviceType")
        }
)
@NamedEntityGraph(
        name = Device.FULL_GRAPH,
        attributeNodes = {
                @NamedAttributeNode(value = "brand"),
                @NamedAttributeNode(value = "category"),
                @NamedAttributeNode(value = "createdBy"),
                @NamedAttributeNode(value = "deviceType"),
                @NamedAttributeNode(value = "images")
        }
)
@Table(name = "device"
//        uniqueConstraints = {
        // The database constraint should ignore the case.
//                @UniqueConstraint(name = "cs_serial_nr_unique", columnNames = {"serial_number"})
//        }
)
@Vetoed
@SequenceGenerator(name = "device_sg", sequenceName = "device_seq", allocationSize = 1, initialValue = 50)
//@Cacheable(true)
// Do not cache the device, it will cause issues when asking for a detailed view with the full graph.
public class Device extends AbstractIdentifiable<Long> implements Serializable {
    public static final String DEFAULT_GRAPH = "device-default-graph";
    public static final String FULL_GRAPH = "device-full-graph";
    public static final String DEVICE_LIST = "device-list-graph";
    @Serial
    private static final long serialVersionUID = 4727835675509500583L;

    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "device_sg")
    private Long id;

    @Size(max = 64)
    @Column(name = "serial_nr")
    private String serialNr;

    @NotNull
    @Size(max = 10)
    @Column(name = "tracker_id")
    private String trackerId;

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

    /**
     * Override of brand category, or in case not known etc.
     */
    @Enumerated(EnumType.STRING)
    @Column(name = "brand_category", length = 1)
    private BrandCategory brandCategory;

    @NotNull
    @Enumerated(EnumType.STRING)
    @Column(name = "age_category")
    private AgeCategory ageCategory;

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

    /**
     * The images of the device.
     */
    @OneToMany(mappedBy = "pk.device", fetch = FetchType.LAZY, cascade = CascadeType.PERSIST)
    // Orde by descending primary key, so the latest image is first.
    @OrderBy("pk.image DESC")
    public Set<DeviceImage> images = new HashSet<>();

    /**
     * The type or class of the device. It is optional because it might be that the device type is not in the list.
     * That is not ideal, we have to find a better solution.
     */
    //TODO Find a way to always incorporate a device type (that is always associated with a single UNU-KEY)
    @JoinColumn(name = "device_type", foreignKey = @ForeignKey(name = "device_type_fk"))
    @ManyToOne(fetch = FetchType.LAZY, optional = true)
    public DeviceType deviceType;

    @JoinColumn(name = "created_by", foreignKey = @ForeignKey(name = "device_created_by_fk"))
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    public User createdBy;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getSerialNr() {
        return serialNr;
    }

    public void setSerialNr(String serialNr) {
        this.serialNr = serialNr;
    }

    public String getTrackerId() {
        return trackerId;
    }

    public void setTrackerId(String trackerId) {
        this.trackerId = trackerId;
    }

    public String getModelType() {
        return modelType;
    }

    public void setModelType(String modelType) {
        this.modelType = modelType;
    }

    public BrandCategory getBrandCategory() {
        return brandCategory;
    }

    public void setBrandCategory(BrandCategory brandCategory) {
        this.brandCategory = brandCategory;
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

    @Transient
    public LocalDateTime getEntryTimeLocal() {
        if (entryTime == null) {
            return null;
        }
        return entryTime.atZone(ZoneId.systemDefault()).toLocalDateTime();
    }

    public Integer getIntakeDurationSecs() {
        return intakeDurationSecs;
    }

    public void setIntakeDurationSecs(Integer intakeDurationSecs) {
        this.intakeDurationSecs = intakeDurationSecs;
    }

    public AgeCategory getAgeCategory() {
        return ageCategory;
    }

    public void setAgeCategory(AgeCategory ageCategory) {
        this.ageCategory = ageCategory;
    }

    public LocalDate getProductionDate() {
        return productionDate;
    }

    public void setProductionDate(LocalDate productionDate) {
        this.productionDate = productionDate;
    }

    @Transient
    public Integer getAge() {
        LocalDate now = LocalDate.now();
        if (productionDate == null) {
            return null;
        }
        return now.getYear() - productionDate.getYear();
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

    @Transient
    public LocalDateTime getExpertReviewTimeLocal() {
        if (expertReviewTime == null) {
            return null;
        }
        return expertReviewTime.atZone(ZoneId.systemDefault()).toLocalDateTime();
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

    public DeviceType getDeviceType() {
        return deviceType;
    }

    public User getCreatedBy() {
        return createdBy;
    }

    public void setCreatedBy(User createdBy) {
        this.createdBy = createdBy;
    }

    public void setDeviceType(DeviceType deviceType) {
        this.deviceType = deviceType;
    }

    public Set<DeviceImage> getImages() {
        return images;
    }

    public void setImages(Set<DeviceImage> images) {
        this.images = images;
    }

    public void addImage(FileDescriptor image) {
        this.images.add(new DeviceImage(this, image));
    }

    public void addRatingPlateImage(FileDescriptor image) {
        this.images.add(new DeviceImage(this, image, true));
    }

    public void removeImage(FileDescriptor image) {
        this.images.remove(new DeviceImage(this, image));
    }
}
