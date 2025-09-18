package nl.saxion.e6.dss.repository;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.enterprise.inject.Typed;
import jakarta.inject.Inject;
import jakarta.persistence.EntityManager;
import jakarta.persistence.criteria.Predicate;
import nl.saxion.e6.dss.domain.DeviceCategory;
import nl.saxion.e6.dss.domain.DeviceCategory_;
import nl.saxion.e6.dss.filter.Cursor;
import nl.saxion.e6.dss.filter.DeviceCategoryFilter;
import nl.saxion.e6.dss.filter.PagedResult;
import nl.saxion.e6.dss.filter.SortDirection;
import org.hibernate.Session;
import org.slf4j.Logger;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;


@ApplicationScoped
@Typed(DeviceCategoryDao.class)
public class DeviceCategoryDao extends AbstractDao<DeviceCategory, Long> {

    @SuppressWarnings("unused")
    @Inject
    private Logger log;

    @Inject
    private EntityManager em;

    public DeviceCategoryDao() {
        super(Long.class, DeviceCategory.class);
    }

    @Override
    protected EntityManager getEntityManager() {
        return em;
    }

    public List<String> listEuCategories(boolean useEu10, boolean standardOnly) {
        var cb = em.getCriteriaBuilder();
        var cq = cb.createQuery(String.class);
        var root = cq.from(getPersistentClass());
        if (standardOnly) {
            cq.where(cb.isTrue(root.get(DeviceCategory_.standard)));
        }
        var path = root.get(useEu10 ? DeviceCategory_.categoryEu10 : DeviceCategory_.categoryEu6);
        cq.select(path).distinct(true);
        cq.orderBy(cb.asc(path));
        var tq = em.createQuery(cq);
        return tq.getResultList();
    }

    /**
     * Lists device categories according specific criteria.
     *
     * @param filter The filter criteria
     * @param cursor The position and size of the result set.
     * @return A list of device category IDs.
     */
    public PagedResult<Long> listCountedCategories(DeviceCategoryFilter filter, Cursor cursor) {
        final var hcb = em.unwrap(Session.class).getCriteriaBuilder();
        var cq = hcb.createQuery(getPrimaryKeyClass());
        var root = cq.from(getPersistentClass());
        var predicates = new ArrayList<Predicate>();
        if (filter.isStandardOnly()) {
            predicates.add(hcb.isTrue(root.get(DeviceCategory_.standard)));
        }
        if (filter.getCategoryEu6() != null) {
            predicates.add(hcb.equal(root.get(DeviceCategory_.categoryEu6), filter.getCategoryEu6()));
        }
        if (filter.getCategoryEu10() != null) {
            predicates.add(hcb.equal(root.get(DeviceCategory_.categoryEu10), filter.getCategoryEu10()));
        }
        cq.where(hcb.and(predicates.toArray(new Predicate[0])));
        return queryIdList(cq, root.get(DeviceCategory_.id), filter.getSortDir(), cursor);
    }

    /**
     * Lists device categories according specific criteria. Return either the total count or the list of matches.
     *
     * @param filter The filter criteria
     * @param cursor The position and size of the result set.
     * @return A list of device category IDs.
     */
    public PagedResult<Long> listCategories(DeviceCategoryFilter filter, Cursor cursor) {
        var cb = em.getCriteriaBuilder();
        var cq = cb.createQuery(cursor.isCountingQuery() ? Long.class : getPrimaryKeyClass());
        var root = cq.from(DeviceCategory.class);
        var predicates = new ArrayList<Predicate>();
        if (filter.getCategoryEu6() != null) {
            predicates.add(cb.equal(root.get(DeviceCategory_.categoryEu6), filter.getCategoryEu6()));
        }
        if (filter.getCategoryEu10() != null) {
            predicates.add(cb.equal(root.get(DeviceCategory_.categoryEu10), filter.getCategoryEu10()));
        }
        cq.where(cb.and(predicates.toArray(new Predicate[0])));
        Long totalCount = null;
        var results = Collections.<Long>emptyList();
        var idPath = root.get(DeviceCategory_.id);
        if (cursor.isCountingQuery()) {
            cq.select(cb.count(idPath));
            totalCount = em.createQuery(cq).getSingleResult();
        } else {
            cq.select(idPath);
            cq.orderBy((filter.getSortDir() == SortDirection.ASC) ? cb.asc(idPath) : cb.desc(idPath));
            var tq = em.createQuery(cq);
            tq.setFirstResult(cursor.getOffset());
            tq.setMaxResults(cursor.getMaxResults());
            results = tq.getResultList();
        }
        return new PagedResult<>(results, cursor, totalCount);
    }
}
