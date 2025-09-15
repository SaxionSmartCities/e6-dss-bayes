package nl.saxion.e6.dss.domain;

import jakarta.enterprise.inject.Vetoed;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.io.Serial;
import java.io.Serializable;

/**
 * The device category model specifies the average Weibull parameters for the specific category of devices. The
 * warranty time specified the numbers of months the shop is providing when selling a device of this category.
 */
@Entity
@NamedEntityGraph(
        name = DeviceCategoryModel.DEFAULT_GRAPH
)
@Table(name = "device_category_model")
@Vetoed
@SequenceGenerator(name = "device_category_model_sg", sequenceName = "device_category_model_seq", allocationSize = 1, initialValue = 50)
@Cacheable(true)
public class DeviceCategoryModel extends ModelPeriod<Long> implements Serializable {
    public static final String DEFAULT_GRAPH = "device-category-model-default-graph";
    @Serial
    private static final long serialVersionUID = 769573379353191558L;

    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "device_category_model_sg")
    private Long id;

    @Positive
    @Column(name = "warranty_months")
    private Integer warrantyMonths;

    @NotNull
    @Positive
    @Column(name = "weibull_scale")
    private Double weibullScale = 10.0;

    @NotNull
    @Positive
    @Column(name = "weibull_shape")
    private Double weibullShape = 2.0;

    @JoinColumn(name = "device_category", foreignKey = @ForeignKey(name = "dcm_device_category_fk"))
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    private DeviceCategory deviceCategory;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Integer getWarrantyMonths() {
        return warrantyMonths;
    }

    public void setWarrantyMonths(Integer warrantyMonths) {
        this.warrantyMonths = warrantyMonths;
    }

    public Double getWeibullScale() {
        return weibullScale;
    }

    public void setWeibullScale(Double weibullScale) {
        this.weibullScale = weibullScale;
    }

    public Double getWeibullShape() {
        return weibullShape;
    }

    public void setWeibullShape(Double weibullShape) {
        this.weibullShape = weibullShape;
    }

    public DeviceCategory getDeviceCategory() {
        return deviceCategory;
    }

    public void setDeviceCategory(DeviceCategory deviceCategory) {
        this.deviceCategory = deviceCategory;
    }
}