package nl.saxion.e6.dss.domain;

import jakarta.enterprise.inject.Vetoed;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.io.Serial;
import java.io.Serializable;

/**
 * The Weibull correction factors for the brand category, dependent on the model version.
 */
@Entity
@NamedEntityGraph(
        name = BrandCategoryModel.DEFAULT_GRAPH
)
@Table(name = "brand_category_model")
@Vetoed
@SequenceGenerator(name = "brand_category_model_sg", sequenceName = "brand_category_model_seq", allocationSize = 1, initialValue = 50)
@Cacheable(true)
public class BrandCategoryModel extends ModelPeriod<Long> implements Serializable {
    public static final String DEFAULT_GRAPH = "brand-category-model-default-graph";
    @Serial
    private static final long serialVersionUID = -9058584216078884171L;

    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "brand_category_model_sg")
    private Long id;

    @JoinColumn(name = "brand_category", foreignKey = @ForeignKey(name = "bcm_brand_category_fk"))
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    private BrandCategory brandCategory;

    @NotNull
    @Positive
    @Column(name = "weibull_scale_factor")
    private double weibullScaleFactor;

    @NotNull
    @Positive
    @Column(name = "weibull_shape_factor")
    private double weibullShapeFactor;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public BrandCategory getBrandCategory() {
        return brandCategory;
    }

    public void setBrandCategory(BrandCategory brandCategory) {
        this.brandCategory = brandCategory;
    }

    public double getWeibullScaleFactor() {
        return weibullScaleFactor;
    }

    public void setWeibullScaleFactor(double weibullScaleFactor) {
        this.weibullScaleFactor = weibullScaleFactor;
    }

    public double getWeibullShapeFactor() {
        return weibullShapeFactor;
    }

    public void setWeibullShapeFactor(double weibullShapeFactor) {
        this.weibullShapeFactor = weibullShapeFactor;
    }
}