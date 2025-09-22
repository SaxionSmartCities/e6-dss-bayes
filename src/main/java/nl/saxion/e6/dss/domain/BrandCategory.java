package nl.saxion.e6.dss.domain;

import jakarta.enterprise.inject.Vetoed;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.io.Serial;
import java.io.Serializable;

/**
 * The brand category as recognized in the market: A, B, Budget.
 */
@Entity
@NamedEntityGraph(
        name = BrandCategory.DEFAULT_GRAPH
)
@Table(name = "brand_category",
        uniqueConstraints = {
                // The database constraint should ignore the case.
                @UniqueConstraint(name = "cs_brand_category_display_name_unique", columnNames = {"display_name"})
        })
@Vetoed
@Cacheable(true)
public class BrandCategory extends AbstractIdentifiable<String> implements Serializable {
    @Serial
    private static final long serialVersionUID = -2354950267854895039L;
    public static final String DEFAULT_GRAPH = "brand-category-default-graph";

    @Id
    @NotNull
    @Size(max = 8)
    @Column(name = "name")
    private String name;

    /**
     * The brand display name.
     */
    @NotNull
    @Size(max = 32)
    @Column(name = "display_name")
    private String displayName;

    public String getId() {
        return name;
    }

    public void setId(String name) {
        this.name = name;
    }

    public String getDisplayName() {
        return displayName;
    }

    public void setDisplayName(String displayName) {
        this.displayName = displayName;
    }

    @Override
    public String toString() {
        return "BrandCategory{" +
                "name='" + name + '\'' +
                '}';
    }
}