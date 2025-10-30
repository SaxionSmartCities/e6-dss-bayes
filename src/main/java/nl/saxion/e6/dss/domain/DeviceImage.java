package nl.saxion.e6.dss.domain;

import jakarta.enterprise.inject.Vetoed;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;

import java.io.Serial;
import java.io.Serializable;

/**
 * Linking class between a device and an image.
 */
@Entity
@NamedEntityGraph(
        name = DeviceImage.DEFAULT_GRAPH
)
@AssociationOverrides({
        @AssociationOverride(name = "pk.device",
                joinColumns = @JoinColumn(name = "device_id"), foreignKey = @ForeignKey(name = "di_device_id")),
        @AssociationOverride(name = "pk.image",
                joinColumns = @JoinColumn(name = "image_id", foreignKey = @ForeignKey(name = "di_image_id")))})
@Table(name = "device_image")
@Vetoed
@Cacheable(true)
public class DeviceImage implements Serializable {
    @Serial
    private static final long serialVersionUID = -2354950267854895039L;
    public static final String DEFAULT_GRAPH = "device-image-default-graph";

    @EmbeddedId
    private DeviceImageId pk;
    /**
     * Is this a rating plate image?
     */
    @NotNull
    @Column(name = "rating_plate_image")
    private boolean ratingPlateImage;

    public DeviceImage() {
    }

    public DeviceImage(Device device, FileDescriptor image) {
        this(device, image, false);
    }

    public DeviceImage(Device device, FileDescriptor image, boolean ratingPlateImage) {
        this.pk = new DeviceImageId(device, image);
        this.ratingPlateImage = ratingPlateImage;
    }

    public DeviceImageId getPk() {
        return pk;
    }

    public void setPk(DeviceImageId pk) {
        this.pk = pk;
    }

    public Device getDevice() {
        return pk.getDevice();
    }

    public FileDescriptor getImage() {
        return pk.getImage();
    }
    
    public boolean isRatingPlateImage() {
        return ratingPlateImage;
    }

    public void setRatingPlateImage(boolean ratingPlateImage) {
        this.ratingPlateImage = ratingPlateImage;
    }
}


