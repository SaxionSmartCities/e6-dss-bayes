package nl.saxion.e6.dss.repository;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.enterprise.inject.Typed;
import jakarta.inject.Inject;
import jakarta.persistence.EntityManager;
import nl.saxion.e6.dss.domain.DeviceCategory;
import nl.saxion.e6.dss.domain.DeviceCategoryModel;
import nl.saxion.e6.dss.domain.ModelVersion;
import org.slf4j.Logger;

import java.time.Instant;
import java.util.List;
import java.util.Optional;


@ApplicationScoped
@Typed(DeviceCategoryModelDao.class)
public class DeviceCategoryModelDao extends AbstractDao<DeviceCategoryModel, Long> {

    @SuppressWarnings("unused")
    @Inject
    private Logger log;

    @Inject
    private EntityManager em;

    public DeviceCategoryModelDao() {
        super(Long.class, DeviceCategoryModel.class);
    }

    @Override
    protected EntityManager getEntityManager() {
        return em;
    }

    public DeviceCategoryModel findLatestByDeviceCategory(DeviceCategory deviceCategory) {
        return em.createQuery(
                        "select dcm from DeviceCategoryModel dcm " +
                                "where dcm.deviceCategory = :deviceCategory and dcm.endTime is null",
                        DeviceCategoryModel.class)
                .setParameter("deviceCategory", deviceCategory)
                .getSingleResult();
    }

    public List<DeviceCategoryModel> listLatest() {
        return em.createQuery(
                        "select dcm from DeviceCategoryModel dcm " +
                                "where dcm.endTime is null",
                        DeviceCategoryModel.class)
                .getResultList();
    }

    public Optional<DeviceCategoryModel> findByDeviceCategoryAndVersion(DeviceCategory deviceCategory, ModelVersion version) {
        var dcms = em.createQuery(
                        "select dcm from DeviceCategoryModel dcm " +
                                "where dcm.deviceCategory = :deviceCategory and " +
                                ":modelStartTime >= dcm.startTime and :modelStartTime < coalesce(dcm.endTime, :now)" +
                                "order by dcm.startTime asc",
                        DeviceCategoryModel.class)
                .setParameter("deviceCategory", deviceCategory)
                .setParameter("modelStartTime", version.getModelTimestamp())
                .setParameter("now", Instant.now())
                .setMaxResults(1)
                .getResultList();
        return dcms.isEmpty() ? Optional.empty() : Optional.of(dcms.getFirst());
    }
}