package nl.saxion.e6.dss.repository;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.enterprise.inject.Typed;
import jakarta.inject.Inject;
import jakarta.persistence.EntityManager;
import nl.saxion.e6.dss.domain.ModelParameterSet;
import nl.saxion.e6.dss.domain.ModelVersion;
import org.slf4j.Logger;

import java.time.Instant;
import java.util.Optional;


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

    public Optional<ModelParameterSet> findByVersion(ModelVersion version) {
        var mpss = em.createQuery(
                        "select mps from ModelParameterSet mps " +
                                "where :modelStartTime >= mps.startTime and :modelStartTime < coalesce(mps.endTime, :now)" +
                                "order by mps.startTime asc",
                        ModelParameterSet.class)
                .setParameter("modelStartTime", version.getModelTimestamp())
                .setParameter("now", Instant.now())
                .setMaxResults(1)
                .getResultList();
        return mpss.isEmpty() ? Optional.empty() : Optional.of(mpss.getFirst());
    }

}