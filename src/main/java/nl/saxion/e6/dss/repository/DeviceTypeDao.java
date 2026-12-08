package nl.saxion.e6.dss.repository;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.enterprise.inject.Typed;
import jakarta.inject.Inject;
import jakarta.persistence.EntityManager;
import jakarta.persistence.criteria.Predicate;
import nl.saxion.e6.dss.domain.DeviceType;
import nl.saxion.e6.dss.domain.DeviceType_;
import nl.saxion.e6.dss.filter.Cursor;
import nl.saxion.e6.dss.filter.DeviceTypeFilter;
import nl.saxion.e6.dss.filter.PagedResult;
import org.hibernate.Session;
import org.slf4j.Logger;

import java.util.ArrayList;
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

    /**
     * Lists device categories according specific criteria.
     *
     * @param filter The filter criteria
     * @param cursor The position and size of the result set.
     * @return A list of device category IDs.
     */
    public PagedResult<Long> listCountedDeviceTypes(DeviceTypeFilter filter, Cursor cursor) {
        final var hcb = em.unwrap(Session.class).getCriteriaBuilder();
        var cq = hcb.createQuery(getPrimaryKeyClass());
        var root = cq.from(getPersistentClass());
        var predicates = new ArrayList<Predicate>();
        if (filter.getDeviceCategory() != null) {
            predicates.add(hcb.equal(root.get(DeviceType_.deviceCategory), filter.getDeviceCategory()));
        }
        if (filter.getSearch() != null) {
            predicates.add(hcb.ilike(root.get(DeviceType_.displayName), "%" + filter.getSearch() + "%"));
        }
        cq.where(hcb.and(predicates.toArray(new Predicate[0])));
        return queryIdList(cq, root.get(DeviceType_.id), filter.getSortDir(), cursor);
    }

}