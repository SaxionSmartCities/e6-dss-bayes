package nl.saxion.e6.dss.repository;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.enterprise.inject.Typed;
import jakarta.inject.Inject;
import jakarta.persistence.EntityManager;
import nl.saxion.e6.dss.domain.DeviceImage;
import nl.saxion.e6.dss.domain.DeviceImageId;
import org.slf4j.Logger;


@ApplicationScoped
@Typed(DeviceImageDao.class)
public class DeviceImageDao extends AbstractDao<DeviceImage, DeviceImageId> {

    @SuppressWarnings("unused")
    @Inject
    private Logger log;

    @Inject
    private EntityManager em;

    public DeviceImageDao() {
        super(DeviceImageId.class, DeviceImage.class);
    }

    @Override
    protected EntityManager getEntityManager() {
        return em;
    }

}