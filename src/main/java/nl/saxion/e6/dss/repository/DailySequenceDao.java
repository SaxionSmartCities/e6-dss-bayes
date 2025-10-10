package nl.saxion.e6.dss.repository;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.enterprise.inject.Typed;
import jakarta.inject.Inject;
import jakarta.persistence.EntityManager;
import nl.saxion.e6.dss.domain.DailySequence;
import org.slf4j.Logger;

import java.time.Instant;
import java.time.ZoneOffset;


@ApplicationScoped
@Typed(DailySequenceDao.class)
public class DailySequenceDao extends AbstractDao<DailySequence, String> {

    @SuppressWarnings("unused")
    @Inject
    private Logger log;

    @Inject
    private EntityManager em;

    public DailySequenceDao() {
        super(String.class, DailySequence.class);
    }

    @Override
    protected EntityManager getEntityManager() {
        return em;
    }

    public String nextValue() {
        var today = Instant.now().atOffset(ZoneOffset.UTC);
        var datePrefix = String.format("%1$ty%1$tj", today);

        // Try to update the counter
        int rows = em.createQuery(
                        "update DailySequence set counter = counter + 1 where datePrefix = :prefix")
                .setParameter("prefix", datePrefix)
                .executeUpdate();
        Integer counter;
        DailySequence dailySequence;
        if (rows == 0) {
            // Insert new row if not exists
            dailySequence = new DailySequence(datePrefix, 1);
            em.persist(dailySequence);
        } else {
            // Retrieve updated counter
            dailySequence = em.createQuery(
                            "select ds from DailySequence ds where ds.datePrefix = :prefix", DailySequence.class)
                    .setParameter("prefix", datePrefix)
                    .getSingleResult();
        }
        return dailySequence.toString();

    }
}