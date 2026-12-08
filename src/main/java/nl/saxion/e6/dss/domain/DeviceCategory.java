package nl.saxion.e6.dss.domain;

import jakarta.enterprise.inject.Vetoed;
import jakarta.persistence.Cacheable;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.NamedEntityGraph;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.io.Serial;
import java.io.Serializable;

/**
 * Detailed description of the UNU product classification and its correlation to other e-waste classifications.
 * UNU means UN University.
 *
 * @See <a href="https://collections.unu.edu/eserv/UNU:6477/RZ_EWaste_Guidelines_LoRes.pdf">E-WASTE STATISTICS</a>
 */
@Entity
@NamedEntityGraph(
        name = DeviceCategory.DEFAULT_GRAPH
)
@Table(name = "device_category")
@Vetoed
@Cacheable(true)
public class DeviceCategory extends AbstractIdentifiable<Long> implements Serializable {
    @Serial
    private static final long serialVersionUID = -2354950267854895039L;
    public static final String DEFAULT_GRAPH = "device-category-default-graph";

    /**
     * The unu-key identifier
     */
    @Id
    private Long id;

    /**
     * The display name of the category.
     */
    @NotNull
    @Size(max = 64)
    @Column(name = "display_name")
    private String displayName;

    /**
     * The description of the category, using examples etc.
     */
    @NotNull
    @Size(max = 256)
    @Column(name = "explanation")
    private String explanation;

    /**
     * The EEE category under EU-6.
     */
    @NotNull
    @Size(max = 64)
    @Column(name = "category_eu6")
    private String categoryEu6;

    /**
     * The EEE category under EU-10.
     */
    @NotNull
    @Size(max = 64)
    @Column(name = "category_eu10")
    private String categoryEu10;

    /**
     * Is this a standard category or a professional equipment category?
     */
    @NotNull
    @Column(name = "standard")
    private boolean standard;

    public DeviceCategory() {
    }

    public DeviceCategory(Long id) {
        this.id = id;
    }

    @Override
    public Long getId() {
        return id;
    }

    @Override
    public void setId(Long id) {
        this.id = id;
    }

    public String getDisplayName() {
        return displayName;
    }

    public void setDisplayName(String displayName) {
        this.displayName = displayName;
    }

    public boolean isStandard() {
        return standard;
    }

    public void setStandard(boolean standard) {
        this.standard = standard;
    }

    public String getExplanation() {
        return explanation;
    }

    public void setExplanation(String description) {
        this.explanation = description;
    }

    public String getCategoryEu6() {
        return categoryEu6;
    }

    public void setCategoryEu6(String categoryEu6) {
        this.categoryEu6 = categoryEu6;
    }

    public String getCategoryEu10() {
        return categoryEu10;
    }

    public void setCategoryEu10(String categoryEu10) {
        this.categoryEu10 = categoryEu10;
    }

    @Override
    public String toString() {
        return "DeviceCategory{" +
                "UNU-key='" + String.format("%04d", id) +
                "'}";
    }
}


