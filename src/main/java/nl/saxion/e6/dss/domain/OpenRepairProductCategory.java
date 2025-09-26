package nl.saxion.e6.dss.domain;

import jakarta.enterprise.inject.Vetoed;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.io.Serial;
import java.io.Serializable;

/**
 * This class represents the relation between our device categories and the Open Repair Product categories.
 * Open Repair has fewer categories.
 */
@Entity
@NamedEntityGraph(
        name = OpenRepairProductCategory.DEFAULT_GRAPH
)
@Table(name = "ords_product_category")
@Vetoed
@Cacheable(true)
public class OpenRepairProductCategory extends AbstractIdentifiable<Long> implements Serializable {
    @Serial
    private static final long serialVersionUID = -2354950267854895039L;
    public static final String DEFAULT_GRAPH = "ords-product-category-default-graph";

    /**
     * Open Repair Product category ID.
     */
    @Id
    private Long id;

    /**
     * The name of the category.
     */
    @NotNull
    @Size(max = 64)
    @Column(name = "name")
    private String name;

    /**
     * The description of the category.
     */
    @NotNull
    @Size(max = 256)
    @Column(name = "description")
    private String description;

    /**
     * The device category as defined by the EU.
     */
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "device_category", foreignKey = @ForeignKey(name = "ords_product_category_device_category_fk"))
    private DeviceCategory deviceCategory;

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

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public DeviceCategory getDeviceCategory() {
        return deviceCategory;
    }

    public void setDeviceCategory(DeviceCategory deviceCategory) {
        this.deviceCategory = deviceCategory;
    }
}