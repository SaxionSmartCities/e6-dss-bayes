package nl.saxion.e6.dss.web;

import jakarta.enterprise.context.SessionScoped;
import jakarta.inject.Named;
import nl.saxion.e6.dss.utils.Logging;
import smile.Network;

import java.io.Serial;
import java.io.Serializable;


/**
 * The Bayes backing bean could also have been a stateful session bean. However, for the sake of simplicity, the
 * choice is made to place it in a session scoped bean. It can always be replaced with a stateful bean.
 *
 * @author Jaap Reitsma
 *
 */
@Named
@SessionScoped
@Logging
public class BayesBacking extends BackingBean implements Serializable {
    @Serial
    private static final long serialVersionUID = 2620263036021662114L;

    public BayesBacking() {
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