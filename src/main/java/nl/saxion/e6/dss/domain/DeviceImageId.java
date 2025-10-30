package nl.saxion.e6.dss.domain;

import jakarta.persistence.Embeddable;
import jakarta.persistence.ForeignKey;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.validation.constraints.NotNull;

import java.io.Serial;
import java.io.Serializable;

/**
 * QueryCache primary key class.
 *
 * @author Jaap Reitsma
 *
 */
@Embeddable
public class DeviceImageId implements Serializable {
    @Serial
    private static final long serialVersionUID = 1316375643745868933L;

    @NotNull
    @ManyToOne
    @JoinColumn(name = "device_id", foreignKey = @ForeignKey(name = "di_device_id"))
    private Device device;

    @NotNull
    @ManyToOne
    @JoinColumn(name = "image_id", foreignKey = @ForeignKey(name = "di_image_fk"))
    private FileDescriptor image;

    public DeviceImageId() {
        this(null, null);
    }

    public FileDescriptor getImage() {
        return image;
    }

    public void setImage(FileDescriptor image) {
        this.image = image;
    }

    public Device getDevice() {
        return device;
    }

    public void setDevice(Device device) {
        this.device = device;
    }

    public DeviceImageId(Device dev, FileDescriptor im) {
        this.device = dev;
        this.image = im;
    }

    @Override
    public final boolean equals(Object o) {
        if (!(o instanceof DeviceImageId that)) {
            return false;
        }
        return device.getId().equals(that.device.getId()) && image.getId().equals(that.image.getId());
    }

    @Override
    public int hashCode() {
        int result = device.getId().hashCode();
        result = 31 * result + image.getId().hashCode();
        return result;
    }
}
