package nl.saxion.e6.dss.repository;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.enterprise.inject.Typed;
import jakarta.inject.Inject;
import jakarta.persistence.EntityManager;
import jakarta.persistence.criteria.Predicate;
import nl.saxion.e6.dss.domain.Device;
import nl.saxion.e6.dss.domain.Device_;
import nl.saxion.e6.dss.filter.Cursor;
import nl.saxion.e6.dss.filter.PagedResult;
import nl.saxion.e6.dss.filter.ResidenceFilter;
import nl.saxion.e6.dss.filter.SortDirection;
import org.slf4j.Logger;

import java.util.ArrayList;
import java.util.Collections;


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

    /**
     * Lists residences according specific criteria.
     *
     * @param filter The filter criteria
     * @param cursor The position and size of the result set.
     * @return A list of address IDs.
     */
    //FIXME Must be completed once filter is implemented
    public PagedResult<Long> listResidences(ResidenceFilter filter, Cursor cursor) {
        var cb = em.getCriteriaBuilder();
        var cq = cb.createQuery(Long.class);
        var root = cq.from(Device.class);
        var predicates = new ArrayList<Predicate>();
        if (filter.getPandId() != null) {
            predicates.add(cb.equal(root.get(Device_.brand), filter.getPandId()));
        }
        cq.where(cb.and(predicates.toArray(new Predicate[0])));
        Long totalCount = null;
        var results = Collections.<Long>emptyList();
        if (cursor.isCountingQuery()) {
            cq.select(cb.count(root.get(Device_.id)));
            totalCount = em.createQuery(cq).getSingleResult();
        } else {
            cq.select(root.get(Device_.id));
            var orderExpr = root.get(Device_.id);
            cq.orderBy((filter.getSortDir() == SortDirection.ASC) ? cb.asc(orderExpr) : cb.desc(orderExpr));
            var tq = em.createQuery(cq);
            tq.setFirstResult(cursor.getOffset());
            tq.setMaxResults(cursor.getMaxResults());
            results = tq.getResultList();
        }
        return new PagedResult<>(results, cursor, totalCount);
    }

}
