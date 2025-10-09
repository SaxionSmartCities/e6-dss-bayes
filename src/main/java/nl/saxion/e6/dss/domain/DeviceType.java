package nl.saxion.e6.dss.domain;

import jakarta.enterprise.inject.Vetoed;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.io.Serial;
import java.io.Serializable;

/**
 * Description of the type of the device, e.g. "TV", "Smart Phone, Toaster".
 */
@Entity
@NamedEntityGraph(
        name = DeviceType.DEFAULT_GRAPH
)
@NamedEntityGraph(
        name = DeviceType.DEVICE_CATEGORY,
        attributeNodes = {
                @NamedAttributeNode(value = "displayName"),
                @NamedAttributeNode(value = "deviceCategory", subgraph = "subgraph.deviceCategory"),
        }, subgraphs = {
        @NamedSubgraph(name = "subgraph.deviceCategory",
                attributeNodes = {
                        @NamedAttributeNode(value = "displayName"),
                }
        )
}
)

@Table(name = "device_type",
        uniqueConstraints = {
                // The database constraint should ignore the case.
                @UniqueConstraint(name = "cs_device_type_unique", columnNames = {"name"})
        })
@Vetoed
@SequenceGenerator(name = "device_type_sg", sequenceName = "device_type_seq", allocationSize = 1, initialValue = 50)
@Cacheable(true)
public class DeviceType extends AbstractIdentifiable<Long> implements Serializable {
    public static final String DEFAULT_GRAPH = "device-type-default-graph";
    public static final String DEVICE_CATEGORY = "device-type-category-graph";
    @Serial
    private static final long serialVersionUID = -9058584216078884171L;

    /**
     * The canonical device_type name, lowercase, no spaces.
     */
    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "device_type_sg")
    private Long id;

    /**
     * The device type in lower case without spaces, for checking uniqueness.
     */
    @NotNull
    @Size(max = 64)
    @Column(name = "name")
    private String name;

    /**
     * The device type as displayed in the GUI.
     */
    @NotNull
    @Size(max = 64)
    @Column(name = "display_name")
    private String displayName;

    @JoinColumn(name = "device_category", foreignKey = @ForeignKey(name = "device_type_category_fk"))
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    public DeviceCategory deviceCategory;

    @Override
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

    public DeviceCategory getDeviceCategory() {
        return deviceCategory;
    }

    public void setDeviceCategory(DeviceCategory deviceCategory) {
        this.deviceCategory = deviceCategory;
    }

    public String getDisplayName() {
        return displayName;
    }

    public void setDisplayName(String displayName) {
        this.displayName = displayName;
    }

    @Override
    public String toString() {
        return "DeviceType{" +
                "id='" + id + '\'' +
                ", displayName='" + displayName + '\'' +
                ", deviceCategory=" + deviceCategory.getId() +
                '}';
    }
}