package nl.saxion.e6.dss.repository;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.enterprise.inject.Typed;
import jakarta.inject.Inject;
import jakarta.persistence.EntityManager;
import jakarta.persistence.criteria.Predicate;
import nl.saxion.e6.dss.domain.Brand;
import nl.saxion.e6.dss.domain.Brand_;
import nl.saxion.e6.dss.filter.BrandFilter;
import nl.saxion.e6.dss.filter.Cursor;
import nl.saxion.e6.dss.filter.PagedResult;
import org.hibernate.Session;
import org.slf4j.Logger;

import java.util.ArrayList;
import java.util.List;


@ApplicationScoped
@Typed(BrandDao.class)
public class BrandDao extends AbstractDao<Brand, Long> {

    @SuppressWarnings("unused")
    @Inject
    private Logger log;

    @Inject
    private EntityManager em;

    public BrandDao() {
        super(Long.class, Brand.class);
    }

    @Override
    protected EntityManager getEntityManager() {
        return em;
    }

    public List<Brand> searchBrandByDisplayName(String contains) {
        return em.createQuery("select b from Brand b where lower(b.displayName) like :contains order by b.displayName asc", Brand.class)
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
    public PagedResult<Long> listCountedBrands(BrandFilter filter, Cursor cursor) {
        final var hcb = em.unwrap(Session.class).getCriteriaBuilder();
        var cq = hcb.createQuery(getPrimaryKeyClass());
        var root = cq.from(getPersistentClass());
        var predicates = new ArrayList<Predicate>();
        if (filter.getBrandCategory() != null) {
            predicates.add(hcb.equal(root.get(Brand_.brandCategory), filter.getBrandCategory()));
        }
        cq.where(hcb.and(predicates.toArray(new Predicate[0])));
        return queryIdList(cq, root.get(Brand_.id), filter.getSortDir(), cursor);
    }

}