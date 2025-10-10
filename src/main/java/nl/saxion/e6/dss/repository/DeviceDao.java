package nl.saxion.e6.dss.repository;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.enterprise.inject.Typed;
import jakarta.inject.Inject;
import jakarta.persistence.EntityManager;
import jakarta.persistence.criteria.Predicate;
import nl.saxion.e6.dss.domain.Device;
import nl.saxion.e6.dss.domain.Device_;
import nl.saxion.e6.dss.filter.Cursor;
import nl.saxion.e6.dss.filter.DeviceFilter;
import nl.saxion.e6.dss.filter.PagedResult;
import org.hibernate.Session;
import org.slf4j.Logger;

import java.util.ArrayList;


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
        cq.where(hcb.and(predicates.toArray(new Predicate[0])));
        return queryIdList(cq, root.get(Device_.id), filter.getSortDir(), cursor);
    }
}
