package nl.saxion.e6.dss.repository;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.enterprise.inject.Typed;
import jakarta.inject.Inject;
import jakarta.persistence.EntityManager;
import nl.saxion.e6.dss.domain.Brand;
import org.slf4j.Logger;

import java.util.List;


@ApplicationScoped
@Typed(BrandDao.class)
public class BrandDao extends AbstractDao<Brand, String> {

    @SuppressWarnings("unused")
    @Inject
    private Logger log;

    @Inject
    private EntityManager em;

    public BrandDao() {
        super(String.class, Brand.class);
    }

    @Override
    protected EntityManager getEntityManager() {
        return em;
    }

    public List<Brand> searchBrandByDisplayName(String startsWith) {
        return em.createQuery("select b from Brand b where lower(b.displayName) like :startsWith order by b.displayName asc", Brand.class)
                .setParameter("startsWith", startsWith.toLowerCase() + "%")
                .getResultList();
    }
}