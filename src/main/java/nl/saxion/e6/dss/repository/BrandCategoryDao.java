package nl.saxion.e6.dss.repository;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.enterprise.inject.Typed;
import jakarta.inject.Inject;
import jakarta.persistence.EntityManager;
import nl.saxion.e6.dss.domain.BrandCategory;
import org.slf4j.Logger;


@ApplicationScoped
@Typed(BrandCategoryDao.class)
public class BrandCategoryDao extends AbstractDao<BrandCategory, String> {

    @SuppressWarnings("unused")
    @Inject
    private Logger log;

    @Inject
    private EntityManager em;

    public BrandCategoryDao() {
        super(String.class, BrandCategory.class);
    }

    @Override
    protected EntityManager getEntityManager() {
        return em;
    }

}