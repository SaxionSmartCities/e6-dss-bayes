package nl.saxion.e6.dss.web;

import jakarta.annotation.PostConstruct;
import jakarta.annotation.PreDestroy;
import jakarta.enterprise.context.SessionScoped;
import jakarta.inject.Named;
import nl.saxion.e6.dss.domain.AgeCategory;
import nl.saxion.e6.dss.domain.BrandCategory;
import nl.saxion.e6.dss.domain.UsageIntensity;
import nl.saxion.e6.dss.domain.VisualCondition;
import nl.saxion.e6.dss.web.util.FacesUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import smile.Network;
import smile.SMILEException;

import java.io.Serial;
import java.io.Serializable;
import java.nio.file.FileSystems;
import java.util.Map;
import java.util.stream.IntStream;


/**
 * The Bayes backing bean could also have been a stateful session bean. However, for the sake of simplicity, the
 * choice is made to place it in a session scoped bean. It can always be replaced with a stateful bean.
 *
 * @author Jaap Reitsma
 *
 */
@Named
@SessionScoped
//@Logging
public class BayesBacking implements Serializable {
    @Serial
    private static final long serialVersionUID = 2620263036021662114L;

    //    @Inject
    private static final Logger logger = LoggerFactory.getLogger(BayesBacking.class);

    private Network net;

    public BayesBacking() {
    }

    @PostConstruct
    public void init() {
        var configDir = System.getProperty("jboss.server.config.dir");
        var modelFileName = "e6-dss.xdsl";
        var modelPath = FileSystems.getDefault().getPath(configDir, modelFileName);
        try {
            net = new Network();
            net.readFile(modelPath.toString());
        } catch (Exception ex) {
            FacesUtils.logError("Error creating XDSL network", ex, null);
            throw ex;
        }
    }

    @PreDestroy
    public void close() {
        if (net != null) {
            net.close();
        }
    }

    public void clearAllEvidence() {
        net.clearAllEvidence();
    }

    public void setWarrantyTime(Double warrantyInMonths) {
        net.setContEvidence("warrantyTime", warrantyInMonths);
    }

    public void setWeibull(Double scale, Double shape) {
        net.setContEvidence("deviceCategoryScale", scale);
        net.setContEvidence("deviceCategoryShape", shape);
    }

    public void setBrandReputationFactors(Double scaleFactor, Double shapeFactor) {
        throw new UnsupportedOperationException("Not implemented yet in our Bayes network");
    }

    public void setBrandReputation(BrandCategory category) {
        final Map<BrandCategory, String> map = Map.of(
                BrandCategory.A, "A_Brand",
                BrandCategory.B, "B_Brand",
                BrandCategory.C, "Budget");
        var outcomeId = getMappedValue("BrandCategory", map, category);
        setEvidence("brand", outcomeId);
    }

    public void setDeviceWorking(Boolean working) {
        String outcomeId = null;
        if (working != null) {
            outcomeId = working ? "OK" : "Fail";
        }
        setEvidence("deviceWorking", outcomeId);
    }

    public void setAge(Double age) {
        if (age == null) {
            logger.debug("Clearing age evidence, isValid = {}", net.isValueValid("actualAge"));
            net.clearEvidence("actualAge");
        } else {
            net.setContEvidence("actualAge", age);
        }
    }

    public void setAgeCategory(AgeCategory category) {
        final Map<AgeCategory, String> map = Map.of(
                AgeCategory.YOUNG, "Young",
                AgeCategory.MIDLIFE, "Midlife",
                AgeCategory.AGING, "Aging",
                AgeCategory.OLD, "Old",
                AgeCategory.ANTIQUE, "Antique");
        var outcomeId = getMappedValue("AgeCategory", map, category);
        setEvidence("actualAgeCategory", outcomeId);
    }

    public void setVisualCondition(VisualCondition condition) {
        final Map<VisualCondition, String> map = Map.of(
                VisualCondition.AS_NEW, "AsNew",
                VisualCondition.GOOD, "Good",
                VisualCondition.FAIR, "Fair",
                VisualCondition.POOR, "Poor");
        var outcomeId = getMappedValue("VisualCondition", map, condition);
        setEvidence("visualCondition", outcomeId);
    }

    public void setUsageIntensity(UsageIntensity usage) {
        final Map<UsageIntensity, String> map = Map.of(
                UsageIntensity.HARDLY_USED, "HardlyUsed",
                UsageIntensity.LIGHT, "Light",
                UsageIntensity.MODERATE, "Moderate",
                UsageIntensity.HEAVY, "Heavy");
        var outcomeId = getMappedValue("UsageIntensity", map, usage);
        setEvidence("usageIntensity", outcomeId);
    }

    private <T> String getMappedValue(String mapName, Map<T, String> map, T key) {
        String outcomeId = null;
        if (key != null) {
            outcomeId = map.get(key);
            if (outcomeId == null) {
                throw new IllegalStateException(String.format("%s has no outcome ID: %s", mapName, key));
            }
        }
        return outcomeId;
    }

    private void setEvidence(String nodeId, String outcomeId) {
        try {
            if (outcomeId == null) {
                net.clearEvidence(nodeId);
            } else {
                net.setEvidence(nodeId, outcomeId);
            }
        } catch (SMILEException ex) {
            if (ex.getErrorCode() == -26) {
                FacesUtils.logError(String.format("Error setting evidence for %s: Conflicting evidence", nodeId), ex, null);
            } else {
                FacesUtils.logError(String.format("Error setting evidence for %s", nodeId), ex, null);
            }
        }
    }

    private double getPosterior(String nodeId, String outcomeId) {
        double posterior = 0;
        if (net.isEvidence(nodeId)) {
            posterior = net.getEvidenceId(nodeId).equals(outcomeId) ? 1.0 : 0.0;
        } else if (net.isValueValid(nodeId)) {
            var posteriors = net.getNodeValue(nodeId);
            // Filter the list and lookup the first(and only) index for a matching outcome_id
            var optIndex = IntStream.range(0, posteriors.length)
                    .filter(ix -> net.getOutcomeId(nodeId, ix).equals(outcomeId))
                    .findFirst();
            posterior = optIndex.isPresent() ? posteriors[optIndex.getAsInt()] : 0.0;
        }
        return posterior;
    }

    //    @Asynchronous
    // Asynchrounous gives a complex error message:
    // WELD-001527: Managed bean declaring a passivating scope has a non-serializable interceptor.
    // Bean:  Managed Bean [class nl.saxion.e6.dss.web.BayesBacking] with qualifiers [@Default @Any @Named]
    // Interceptor: InterceptorMetadataImpl [javaClass=class org.glassfish.enterprise.concurrent.AsynchronousInterceptor]"}}
    public void updateBeliefs() {
        net.updateBeliefs();
    }

    public double getSaleabilityPosterior() {
        return getPosterior("saleability", "Good");
    }

    public double getSparePartsQualityPosterior() {
        return getPosterior("sparePartsQuality", "Good");
    }

    public double getDeviceFailInWarrantyPosterior() {
        return getPosterior("deviceStillWorking", "Fail");
    }

    public double getEstimatedQualityPosterior() {
        return getPosterior("estimatedQuality", "High");
    }

    public void test() {
        try (Network net = new Network()) {
            net.readFile("E:\\Projects\\Saxion\\E6\\E6-dss-app\\data\\VentureBN.xdsl");
            net.setEvidence("Forecast", "Moderate");
            net.updateBeliefs();
            double[] beliefs = net.getNodeValue("Success");
            for (int i = 0; i < beliefs.length; i++) {
                System.out.println(net.getOutcomeId("Success", i) + " = " + beliefs[i]);
            }
        }
    }
}