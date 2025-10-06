package nl.saxion.e6.dss.repository;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.enterprise.inject.Typed;
import jakarta.inject.Inject;
import jakarta.persistence.EntityManager;
import nl.saxion.e6.dss.domain.ModelVersion;
import org.slf4j.Logger;


@ApplicationScoped
@Typed(ModelVersionDao.class)
public class ModelVersionDao extends AbstractDao<ModelVersion, Long> {

    @SuppressWarnings("unused")
    @Inject
    private Logger log;

    @Inject
    private EntityManager em;

    public ModelVersionDao() {
        super(Long.class, ModelVersion.class);
    }

    @Override
    protected EntityManager getEntityManager() {
        return em;
    }

    public ModelVersion findLatest() {
        return em.createQuery(
                        "select mv from ModelVersion mv order by mv.modelTimestamp desc",
                        ModelVersion.class)
                .setMaxResults(1)
                .getSingleResult();
    }
}