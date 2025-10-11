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
@Table(name = "brand",
        uniqueConstraints = {
                // The database constraint should ignore the case.
                @UniqueConstraint(name = "cs_brand_name_unique", columnNames = {"name"})
        })
@Vetoed
@SequenceGenerator(name = "brand_sg", sequenceName = "brand_seq", allocationSize = 1, initialValue = 50)
@Cacheable(true)
public class Brand extends AbstractIdentifiable<Long> implements Serializable {
    public static final String DEFAULT_GRAPH = "brand-default-graph";
    @Serial
    private static final long serialVersionUID = -9058584216078884171L;

    /**
     * The canonical brand name, lowercase, no spaces.
     */
    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "brand_sg")
    private Long id;

    /**
     * The brand in lower case without spaces, for checking uniqueness.
     */
    @NotNull
    @Size(max = 64)
    @Column(name = "name")
    private String name;

    /**
     * The brand name as displayed in the GUI.
     */
    @NotNull
    @Size(max = 64)
    @Column(name = "display_name")
    private String displayName;

    @Enumerated(EnumType.STRING)
    @Column(name = "brand_category", length = 1)
    private BrandCategory brandCategory;

    @Override
    public Long getId() {
        return id;
    }

    @Override
    public void setId(Long id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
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