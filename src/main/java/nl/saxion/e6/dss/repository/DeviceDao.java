package nl.saxion.e6.dss.repository;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.enterprise.inject.Typed;
import jakarta.inject.Inject;
import jakarta.persistence.EntityManager;
import jakarta.persistence.criteria.Predicate;
import nl.saxion.e6.dss.domain.Device;
import nl.saxion.e6.dss.domain.Device_;
import nl.saxion.e6.dss.domain.FileDescriptor;
import nl.saxion.e6.dss.filter.Cursor;
import nl.saxion.e6.dss.filter.DeviceFilter;
import nl.saxion.e6.dss.filter.PagedResult;
import org.hibernate.Session;
import org.slf4j.Logger;

import java.time.ZoneId;
import java.util.ArrayList;
import java.util.List;


@ApplicationScoped
@Typed(DeviceDao.class)
public class DeviceDao extends AbstractDao<Device, Long> {

    @SuppressWarnings("unused")
    @Inject
    private Logger log;

    @Inject
    private EntityManager em;

    public DeviceDao() {
        super(Long.class, Device.class);
    }

    @Override
    protected EntityManager getEntityManager() {
        return em;
    }

    public PagedResult<Long> listCountedDevices(DeviceFilter filter, Cursor cursor) {
        final var hcb = em.unwrap(Session.class).getCriteriaBuilder();
        var cq = hcb.createQuery(getPrimaryKeyClass());
        var root = cq.from(getPersistentClass());
        var predicates = new ArrayList<Predicate>();
        if (filter.getBrand() != null) {
            predicates.add(hcb.equal(root.get(Device_.brand), filter.getBrand()));
        }
        if (filter.getCategory() != null) {
            predicates.add(hcb.equal(root.get(Device_.category), filter.getCategory()));
        }
        if (filter.getSince() != null) {
            predicates.add(hcb.greaterThanOrEqualTo(root.get(Device_.entryTime),
                    filter.getSince().atZone(ZoneId.of("Europe/Amsterdam")).toInstant()));
        }
        if (filter.getUntil() != null) {
            predicates.add(hcb.lessThanOrEqualTo(root.get(Device_.entryTime),
                    filter.getUntil().atZone(ZoneId.of("Europe/Amsterdam")).toInstant()));
        }
        cq.where(hcb.and(predicates.toArray(new Predicate[0])));
        return queryIdList(cq, root.get(Device_.id), filter.getSortDir(), cursor);
    }

    public List<FileDescriptor> findImagesByDevice(Device device) {
        return em.createQuery(
                        "select di.pk.image from DeviceImage di " +
                                "where di.pk.device = :device " +
                                "order by di.pk.image.id desc",
                        FileDescriptor.class)
                .setParameter("device", device)
                .getResultList();
    }

    public List<FileDescriptor> findRatingPlateImagesByDevice(Device device) {
        return em.createQuery(
                        "select di.pk.image from DeviceImage di " +
                                "where di.pk.device = :device and di.ratingPlateImage = true " +
                                "order by di.pk.image.id desc",
                        FileDescriptor.class)
                .setParameter("device", device)
                .getResultList();
    }

}
