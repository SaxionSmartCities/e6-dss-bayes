package nl.saxion.e6.dss.repository;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.enterprise.inject.Typed;
import jakarta.inject.Inject;
import jakarta.persistence.EntityManager;
import nl.saxion.e6.dss.domain.DeviceType;
import org.slf4j.Logger;

import java.util.List;


@ApplicationScoped
@Typed(DeviceTypeDao.class)
public class DeviceTypeDao extends AbstractDao<DeviceType, Long> {

    @SuppressWarnings("unused")
    @Inject
    private Logger log;

    @Inject
    private EntityManager em;

    public DeviceTypeDao() {
        super(Long.class, DeviceType.class);
    }

    @Override
    protected EntityManager getEntityManager() {
        return em;
    }

    public List<DeviceType> searchDeviceTypeByDisplayName(String contains) {
        return em.createQuery("select dt from DeviceType dt where lower(dt.displayName) like :contains order by dt.displayName asc", DeviceType.class)
                .setParameter("contains", "%" + contains.toLowerCase() + "%")
                .getResultList();
    }
}