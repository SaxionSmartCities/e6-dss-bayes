package nl.saxion.e6.dss.domain;

import jakarta.enterprise.inject.Vetoed;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.PositiveOrZero;

import java.io.Serializable;

/**
 * Set of def
 * ault parameters and parameters used to present the analysis, like cut-off values for the traffic light presentation.
 */
@Entity
@NamedEntityGraph(
        name = ModelParameterSet.DEFAULT_GRAPH
)
@Table(name = "model_parameter_set")
@Vetoed
@SequenceGenerator(name = "model_parameter_set_sg", sequenceName = "model_parameter_set_seq", allocationSize = 1, initialValue = 50)
@Cacheable(true)
public class ModelParameterSet extends ModelPeriod<Long> implements Serializable {
    public static final String DEFAULT_GRAPH = "model-parameter-set-default-graph";

    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "model_parameter_set_sg")
    private Long id;

    @NotNull
    @Positive
    @Column(name = "default_warranty_months")
    private int defaultWarrantyMonths = 12;

    @NotNull
    @Positive
    @Column(name = "default_weibull_scale")
    private double defaultWeibullScale = 10.0;

    @NotNull
    @Positive
    @Column(name = "default_weibull_shape")
    private double defaultWeibullShape = 2.0;

    @NotNull
    @PositiveOrZero
    @Column(name = "max_fail_in_warranty_chance")
    private double maxFailInWarrantyChance = 0.05;

    @NotNull
    @PositiveOrZero
    @Column(name = "min_saleability_good_chance")
    private double minSaleabilityGoodChance = 0.50;

    @NotNull
    @PositiveOrZero
    @Column(name = "min_spare_parts_good_chance")
    private double minSparePartsGood_Chance = 0.50;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public int getDefaultWarrantyMonths() {
        return defaultWarrantyMonths;
    }

    public void setDefaultWarrantyMonths(int defaultWarrantyMonths) {
        this.defaultWarrantyMonths = defaultWarrantyMonths;
    }

    public double getDefaultWeibullScale() {
        return defaultWeibullScale;
    }

    public void setDefaultWeibullScale(double defaultWeibullScale) {
        this.defaultWeibullScale = defaultWeibullScale;
    }

    public double getDefaultWeibullShape() {
        return defaultWeibullShape;
    }

    public void setDefaultWeibullShape(double defaultWeibullShape) {
        this.defaultWeibullShape = defaultWeibullShape;
    }

    public double getMaxFailInWarrantyChance() {
        return maxFailInWarrantyChance;
    }

    public void setMaxFailInWarrantyChance(double maxFailInWarrantyChance) {
        this.maxFailInWarrantyChance = maxFailInWarrantyChance;
    }

    public double getMinSaleabilityGoodChance() {
        return minSaleabilityGoodChance;
    }

    public void setMinSaleabilityGoodChance(double minSaleabilityGoodChance) {
        this.minSaleabilityGoodChance = minSaleabilityGoodChance;
    }

    public double getMinSparePartsGood_Chance() {
        return minSparePartsGood_Chance;
    }

    public void setMinSparePartsGood_Chance(double minSparePartsGood_Chance) {
        this.minSparePartsGood_Chance = minSparePartsGood_Chance;
    }
}