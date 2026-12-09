package nl.saxion.e6.dss.service;

import jakarta.annotation.PostConstruct;
import jakarta.annotation.PreDestroy;
import jakarta.enterprise.context.Dependent;
import jakarta.inject.Inject;
import jakarta.inject.Named;
import nl.saxion.e6.dss.domain.AgeCategory;
import nl.saxion.e6.dss.domain.BrandCategory;
import nl.saxion.e6.dss.domain.TechnicalCondition;
import nl.saxion.e6.dss.domain.UsageIntensity;
import nl.saxion.e6.dss.domain.VisualCondition;
import nl.saxion.e6.dss.web.util.FacesUtils;
import org.slf4j.Logger;
import smile.DiscretizationInterval;
import smile.Network;
import smile.SMILEException;

import java.io.Serial;
import java.io.Serializable;
import java.nio.file.FileSystems;
import java.util.Comparator;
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
@Dependent
//@Logging
public class BayesService implements Serializable {
    @Serial
    private static final long serialVersionUID = -1058922131480974835L;

    @Inject
    private Logger logger;

    private Network net;

    public BayesService() {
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
            FacesUtils.addError("Error creating XDSL network", ex, null);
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
                logger.debug("Clearing evidence, isValid = {} temp evidence {}", net.isValueValid(nodeId), net.hasTemporalEvidence(nodeId));
                net.clearEvidence(nodeId);
            } else {
                net.setEvidence(nodeId, outcomeId);
            }
        } catch (SMILEException ex) {
            if (ex.getErrorCode() == -26) {
                FacesUtils.addError(String.format("Error setting evidence for %s: Conflicting evidence", nodeId), ex, null);
            } else {
                FacesUtils.addError(String.format("Error setting evidence for %s", nodeId), ex, null);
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

    private String findBestOutcomeId(String nodeId) {
        String outcome = null;
        if (net.isEvidence(nodeId)) {
            throw new IllegalStateException("Cannot get best outcome for evidence node");
        } else if (net.isValueValid(nodeId)) {
            var posteriors = net.getNodeValue(nodeId);
            // Filter the list and lookup the first(and only) index for a matching outcome_id
            int ix = IntStream.range(0, posteriors.length)
                    .boxed()
                    .max(Comparator.comparingDouble(i -> posteriors[i])).orElse(-1);
            if (ix < 0) {
                throw new IllegalStateException("No most probable outcome found for node " + nodeId);
            }
            outcome = net.getOutcomeId(nodeId, ix);
        }
        return outcome;
    }

    /**
     * Get the statistics values for the given (continuous) node.
     * Index 0 is mean, 1 is stddev, 3 is minimum, 3 is maximum.
     *
     * @param nodeId the id of the node
     * @return Array of statistics values.
     */
    public double[] getStatisticsValues(String nodeId) {
        return net.getNodeSampleStats(nodeId);
    }

    public void dumpStatistics(String nodeId) {
        double[] stats = net.getNodeSampleStats(nodeId);
        logger.debug("Stats {}: Mean = {}, stddev = {}, min = {}, max = {} ", nodeId, stats[0], stats[1], stats[2], stats[3]);
    }

    public double getNodeMean(String nodeId) {
        return net.getNodeMean(nodeId);
    }

    public double getMostProbableValue(String nodeId) {
        double v = 0;
        if (net.isEvidence(nodeId)) {
            throw new IllegalStateException("Cannot get most probable value for evidence node");
        } else if (net.isValueDiscretized(nodeId)) {
            DiscretizationInterval[] iv = net.getNodeEquationDiscretization(nodeId);
            // The low and high boundary of the total range
            double[] bounds = net.getNodeEquationBounds(nodeId);
            double[] beliefs = net.getNodeValue(nodeId);
            int ix = IntStream.range(0, beliefs.length)
                    .boxed()
                    .max(Comparator.comparingDouble(i -> beliefs[i])).orElse(-1);
            if (ix < 0) {
                throw new IllegalStateException("No most probable value found for node " + nodeId);
            }
            double lo = ix == 0 ? bounds[0] : iv[ix - 1].boundary;
            double hi = iv[ix].boundary;
            v = lo + (hi - lo) / 2;
        } else {
            double[] stats = net.getNodeSampleStats(nodeId);
            logger.debug("Stats {}: Mean = {}, stddev = {}, min = {}, max = {} ", nodeId, stats[0], stats[1], stats[2], stats[3]);
        }
        return v;
    }

    public void dumpEquationValues(String nodeId) {
        if (net.isEvidence(nodeId)) {
            logger.debug("Node {} has evidence set: {}", nodeId, net.getContEvidence(nodeId));
        } else if (net.isValueDiscretized(nodeId)) {
            // The hi boundary of each discretization interval
            DiscretizationInterval[] iv = net.getNodeEquationDiscretization(nodeId);
            double[] bounds = net.getNodeEquationBounds(nodeId);
            double[] beliefs = net.getNodeValue(nodeId);
            double lo = bounds[0];
            for (int i = 0; i < beliefs.length; i++) {
                double hi = iv[i].boundary;
                String id = iv[i].id;
                if (beliefs[i] > 1E-3) {
                    logger.debug("\tP({} {} in {}..{}) = {}", nodeId, id, lo, hi, beliefs[i]);
                }
                lo = hi;
            }
        } else {
            double[] stats = net.getNodeSampleStats(nodeId);
            logger.debug("Stats {}: Mean = {}, stddev = {}, min = {}, max = {} ", nodeId, stats[0], stats[1], stats[2], stats[3]);
        }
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

    public double getRealTechnicalAgeMean() {
        return net.getNodeMean("realTechnicalAge");
    }

    public double getRealTechnicalAgeStdDev() {
        return net.getNodeStdDev("realTechnicalAge");
    }

    private final static Map<String, TechnicalCondition> TECHNICAL_CONDITION_OUTCOME_IDS = Map.of(
            "Excellent", TechnicalCondition.EXCELLENT,
            "Good", TechnicalCondition.GOOD,
            "Fair", TechnicalCondition.FAIR,
            "Dubious", TechnicalCondition.DUBIOUS,
            "Obsolete", TechnicalCondition.OBSOLETE
    );

    public TechnicalCondition getTechnicalCondition() {
        String outcomeId = findBestOutcomeId("technicalCondition");
        TechnicalCondition tc = TECHNICAL_CONDITION_OUTCOME_IDS.get(outcomeId);
        if (tc == null) {
            throw new IllegalArgumentException("No TechnicalCondition found for outcomeId " + outcomeId);
        }
        return tc;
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

    /*
     DSL_OKAY 0

DSL_GENERAL_ERROR -1

DSL_OUT_OF_RANGE -2

DSL_NO_ITEM -3

DSL_INVALID_VALUE -4

DSL_NO_USEFUL_SAMPLES -5

DSL_CANT_SOLVE_EQUATION -6

DSL_CYCLE_DETECTED -11

DSL_WRONG_NUM_STATES -19

DSL_CONFLICTING_EVIDENCE -26

DSL_ILLEGAL_ID -30

DSL_DUPLICATED_ID -32

DSL_OUT_OF_MEMORY -42

DSL_ZERO_POTENTIAL -43

DSL_WRONG_NODE_TYPE -51

DSL_WRONG_ELEMENT_TYPE -52

DSL_INTERRUPTED -99

DSL_FILE_READ -100

DSL_FILE_WRITE -101

DSL_END_OF_FILE -102

DSL_WRONG_FILE -103

DSL_NO_MORE_TOKENS -111

DSL_LEXICAL_ERROR -126

DSL_SYNTAX_ERROR -127

DSL_UNEXPECTED_EOF -128

DSL_FIELD_NOT_FOUND -129

*/
}