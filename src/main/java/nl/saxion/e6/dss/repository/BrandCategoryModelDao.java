package nl.saxion.e6.dss.repository;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.enterprise.inject.Typed;
import jakarta.inject.Inject;
import jakarta.persistence.EntityManager;
import nl.saxion.e6.dss.domain.BrandCategory;
import nl.saxion.e6.dss.domain.BrandCategoryModel;
import nl.saxion.e6.dss.domain.ModelVersion;
import org.slf4j.Logger;

import java.time.Instant;
import java.util.Optional;


@ApplicationScoped
@Typed(BrandCategoryModelDao.class)
public class BrandCategoryModelDao extends AbstractDao<BrandCategoryModel, Long> {

    @SuppressWarnings("unused")
    @Inject
    private Logger log;

    @Inject
    private EntityManager em;

    public BrandCategoryModelDao() {
        super(Long.class, BrandCategoryModel.class);
    }

    @Override
    protected EntityManager getEntityManager() {
        return em;
    }

    public BrandCategoryModel findLatestByBrandCategory(BrandCategory brandCategory) {
        return em.createQuery(
                        "select bcm from BrandCategoryModel bcm " +
                                "where bcm.brandCategory = :brandCategory and bcm.endTime is null",
                        BrandCategoryModel.class)
                .setParameter("brandCategory", brandCategory)
                .getSingleResult();
    }

    public Optional<BrandCategoryModel> findByBrandCategoryAndVersion(BrandCategory brandCategory, ModelVersion version) {
        var bcms = em.createQuery(
                        "select bcm from BrandCategoryModel bcm " +
                                "where bcm.brandCategory = :brandCategory and " +
                                ":modelStartTime >= bcm.startTime and :modelStartTime < coalesce(bcm.endTime, :now)" +
                                "order by bcm.startTime asc",
                        BrandCategoryModel.class)
                .setParameter("brandCategory", brandCategory)
                .setParameter("modelStartTime", version.getModelTimestamp())
                .setParameter("now", Instant.now())
                .setMaxResults(1)
                .getResultList();
        return bcms.isEmpty() ? Optional.empty() : Optional.of(bcms.getFirst());
    }

}