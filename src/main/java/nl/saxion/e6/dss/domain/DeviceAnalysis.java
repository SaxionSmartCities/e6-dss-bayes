package nl.saxion.e6.dss.domain;

import jakarta.enterprise.inject.Vetoed;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;

import java.io.Serial;
import java.io.Serializable;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;

/**
 * Each run of (one of) the model(s) gives a new analysis entry. This structure allows for rerunning experiments.
 */
@Entity
@NamedEntityGraph(
        name = DeviceAnalysis.DEFAULT_GRAPH
)
@NamedEntityGraph(
        name = DeviceAnalysis.DEVICE_GRAPH,
        attributeNodes = {
                @NamedAttributeNode(value = "device", subgraph = "subgraph.device")},
        subgraphs = {
                @NamedSubgraph(name = "subgraph.device",
                        attributeNodes = {
                                @NamedAttributeNode(value = "brand"),
                                @NamedAttributeNode(value = "category"),
                                @NamedAttributeNode(value = "deviceType")
                        })
        }
)
@Table(name = "device_analysis")
@Vetoed
@SequenceGenerator(name = "device_analysis_sg", sequenceName = "device_analysis_seq", allocationSize = 1, initialValue = 50)
@Cacheable(true)
public class DeviceAnalysis extends AbstractIdentifiable<Long> implements Serializable {
    public static final String DEFAULT_GRAPH = "device-analysis-default-graph";
    public static final String DEVICE_GRAPH = "device-analysis-device-graph";
    @Serial
    private static final long serialVersionUID = 8324712498367613459L;

    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "device_analysis_sg")
    private Long id;

    @JoinColumn(name = "device", foreignKey = @ForeignKey(name = "device_analysis_device_fk"))
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    private Device device;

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
    @Column(name = "real_technical_age_mean")
    private double realTechnicalAgeMean;

    @NotNull
    @PositiveOrZero
    @Column(name = "real_technical_age_std_dev")
    private double realTechnicalAgeStdDev;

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

    public Device getDevice() {
        return device;
    }

    public void setDevice(Device device) {
        this.device = device;
    }

    public Instant getAnalysisTime() {
        return analysisTime;
    }

    public void setAnalysisTime(Instant analysisTime) {
        this.analysisTime = analysisTime;
    }

    @Transient
    public LocalDateTime getAnalysisTimeLocal() {
        if (analysisTime == null) {
            return null;
        }
        return analysisTime.atZone(ZoneId.systemDefault()).toLocalDateTime();
    }

    public AgeCategory getAgeCategory() {
        return ageCategory;
    }

    public void setAgeCategory(AgeCategory ageCategory) {
        this.ageCategory = ageCategory;
    }

    public TechnicalCondition getTechnicalCondition() {
        return technicalCondition;
    }

    public void setTechnicalCondition(TechnicalCondition technicalCondition) {
        this.technicalCondition = technicalCondition;
    }

    public RRRDecision getModelDecision() {
        return modelDecision;
    }

    public void setModelDecision(RRRDecision modelDecision) {
        this.modelDecision = modelDecision;
    }

    public double getDeviceFailDuringWarranty() {
        return deviceFailDuringWarranty;
    }

    public void setDeviceFailDuringWarranty(double deviceFailDuringWarranty) {
        this.deviceFailDuringWarranty = deviceFailDuringWarranty;
    }

    public double getEstimatedQualityGood() {
        return estimatedQualityGood;
    }

    public void setEstimatedQualityGood(double estimatedQualityGood) {
        this.estimatedQualityGood = estimatedQualityGood;
    }

    public double getRealTechnicalAgeMean() {
        return realTechnicalAgeMean;
    }

    public void setRealTechnicalAgeMean(double realTechnicalAgeMean) {
        this.realTechnicalAgeMean = realTechnicalAgeMean;
    }

    public double getRealTechnicalAgeStdDev() {
        return realTechnicalAgeStdDev;
    }

    public void setRealTechnicalAgeStdDev(double realTechnicalAgeStdDev) {
        this.realTechnicalAgeStdDev = realTechnicalAgeStdDev;
    }

    public double getSaleability() {
        return saleability;
    }

    public void setSaleability(double saleability) {
        this.saleability = saleability;
    }

    public double getSparePartsQuality() {
        return sparePartsQuality;
    }

    public void setSparePartsQuality(double sparePartsQuality) {
        this.sparePartsQuality = sparePartsQuality;
    }

    public ModelVersion getModelVersion() {
        return modelVersion;
    }

    public void setModelVersion(ModelVersion modelVersion) {
        this.modelVersion = modelVersion;
    }
}