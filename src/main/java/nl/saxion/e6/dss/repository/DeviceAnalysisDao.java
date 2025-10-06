package nl.saxion.e6.dss.repository;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.enterprise.inject.Typed;
import jakarta.inject.Inject;
import jakarta.persistence.EntityManager;
import nl.saxion.e6.dss.domain.DeviceAnalysis;
import org.slf4j.Logger;


@ApplicationScoped
@Typed(DeviceAnalysisDao.class)
public class DeviceAnalysisDao extends AbstractDao<DeviceAnalysis, Long> {

    @SuppressWarnings("unused")
    @Inject
    private Logger log;

    @Inject
    private EntityManager em;

    public DeviceAnalysisDao() {
        super(Long.class, DeviceAnalysis.class);
    }

    @Override
    protected EntityManager getEntityManager() {
        return em;
    }

}
