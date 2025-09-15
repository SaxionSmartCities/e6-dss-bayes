package nl.saxion.e6.dss.domain;

import jakarta.enterprise.inject.Vetoed;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.io.Serial;
import java.io.Serializable;

/**
 * A device brand, e.g. Liebherr, Miele.
 */
@Entity
@NamedEntityGraph(
        name = Brand.DEFAULT_GRAPH
)
@Table(name = "brand",
        uniqueConstraints = {
                // The database constraint should ignore the case.
                @UniqueConstraint(name = "cs_brand_unique", columnNames = {"name"})
        })
@Vetoed
@SequenceGenerator(name = "brand_sg", sequenceName = "brand_seq", allocationSize = 1, initialValue = 50)
@Cacheable(true)
public class Brand extends AbstractIdentifiable<Long> implements Serializable {
    public static final String DEFAULT_GRAPH = "xbrand-default-graph";
    @Serial
    private static final long serialVersionUID = -9058584216078884171L;

    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "brand_sg")
    private Long id;

    /**
     * The canonical brand name, lowercased.
     */
    @NotNull
    @Size(max = 32)
    @Column(name = "name")
    private String name;

    /**
     * The brand name as displayed in the GUI.
     */
    @NotNull
    @Size(max = 32)
    @Column(name = "display_name")
    private String displayName;

    @JoinColumn(name = "brand_category", foreignKey = @ForeignKey(name = "brand_brand_category_fk"))
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    private BrandCategory brandCategory;

    public Long getId() {
        return id;
    }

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
}