package nl.saxion.e6.dss.domain;

import jakarta.enterprise.inject.Vetoed;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.io.Serial;
import java.io.Serializable;

/**
 * A device brand, e.g. Miele, Siemens.
 */
@Entity
@NamedEntityGraph(
        name = Brand.DEFAULT_GRAPH
)
@Table(name = "brand")
@Vetoed
@Cacheable(true)
public class Brand extends AbstractIdentifiable<String> implements Serializable {
    public static final String DEFAULT_GRAPH = "brand-default-graph";
    @Serial
    private static final long serialVersionUID = -9058584216078884171L;

    /**
     * The canonical brand name, lowercase, no spaces.
     */
    @Id
    private String id;

    /**
     * The brand name as displayed in the GUI.
     */
    @NotNull
    @Size(max = 64)
    @Column(name = "display_name")
    private String displayName;

    @Enumerated(EnumType.STRING)
    @Column(name = "brand_category")
    private BrandCategory brandCategory;

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getDisplayName() {
        return displayName;
    }

    public void setDisplayName(String displayName) {
        this.displayName = displayName;
    }

    public BrandCategory getBrandCategory() {
        return brandCategory;
    }

    public void setBrandCategory(BrandCategory brandCategory) {
        this.brandCategory = brandCategory;
    }

    @Override
    public String toString() {
        return "Brand{" +
                "id='" + id + '\'' +
                ", displayName='" + displayName + '\'' +
                ", brandCategory=" + brandCategory +
                '}';
    }
}