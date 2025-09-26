package nl.saxion.e6.dss.repository;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.enterprise.inject.Typed;
import jakarta.inject.Inject;
import jakarta.persistence.EntityManager;
import nl.saxion.e6.dss.domain.ModelParameterSet;
import org.slf4j.Logger;


@ApplicationScoped
@Typed(ModelParameterSetDao.class)
public class ModelParameterSetDao extends AbstractDao<ModelParameterSet, Long> {

    @SuppressWarnings("unused")
    @Inject
    private Logger log;

    @Inject
    private EntityManager em;

    public ModelParameterSetDao() {
        super(Long.class, ModelParameterSet.class);
    }

    @Override
    protected EntityManager getEntityManager() {
        return em;
    }

    public ModelParameterSet findLatest() {
        return em.createQuery(
                        "select mps from ModelParameterSet mps " +
                                "where mps.endTime is null",
                        ModelParameterSet.class)
                .getSingleResult();
    }
}