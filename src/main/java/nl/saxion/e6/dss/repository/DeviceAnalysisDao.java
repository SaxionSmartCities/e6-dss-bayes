package nl.saxion.e6.dss.repository;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.enterprise.inject.Typed;
import jakarta.inject.Inject;
import jakarta.persistence.EntityManager;
import jakarta.persistence.criteria.Predicate;
import nl.saxion.e6.dss.domain.*;
import nl.saxion.e6.dss.filter.Cursor;
import nl.saxion.e6.dss.filter.DeviceAnalysisFilter;
import nl.saxion.e6.dss.filter.PagedResult;
import org.hibernate.Session;
import org.slf4j.Logger;

import java.time.ZoneId;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;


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

    public PagedResult<Long> listCountedDeviceAnalysis(DeviceAnalysisFilter filter, Cursor cursor) {
        final var hcb = em.unwrap(Session.class).getCriteriaBuilder();
        var cq = hcb.createQuery(getPrimaryKeyClass());
        var root = cq.from(getPersistentClass());
        var predicates = new ArrayList<Predicate>();
        if (filter.getVersion() != null) {
            predicates.add(hcb.equal(root.get(DeviceAnalysis_.modelVersion), filter.getVersion()));
        }

        if (filter.getSince() != null) {
            predicates.add(hcb.greaterThanOrEqualTo(root.get(DeviceAnalysis_.device).get(Device_.entryTime),
                    filter.getSince().atZone(ZoneId.of("Europe/Amsterdam")).toInstant()));
        }
        if (filter.getUntil() != null) {
            predicates.add(hcb.lessThanOrEqualTo(root.get(DeviceAnalysis_.device).get(Device_.entryTime),
                    filter.getUntil().atZone(ZoneId.of("Europe/Amsterdam")).toInstant()));
        }
        cq.where(hcb.and(predicates.toArray(new Predicate[0])));
        return queryIdList(cq, root.get(DeviceAnalysis_.id), filter.getSortDir(), cursor);
    }

    public Optional<DeviceAnalysis> findByDeviceAndModelVersion(Device device, ModelVersion modelVersion) {
        var versions = em.createQuery(
                        "select da from DeviceAnalysis da " +
                                "where da.device = :device and da.modelVersion = :modelVersion ",
                        DeviceAnalysis.class)
                .setParameter("device", device)
                .setParameter("modelVersion", modelVersion)
                .getResultList();
        return versions.isEmpty() ? Optional.empty() : Optional.of(versions.getFirst());
    }

    public List<ModelVersion> findModelVersionsByDevice(Device device) {
        return em.createQuery(
                        "select da.modelVersion from DeviceAnalysis da " +
                                "where da.device = device " +
                                "order by da.modelVersion.modelTimestamp desc",
                        ModelVersion.class)
                .getResultList();
    }
}

