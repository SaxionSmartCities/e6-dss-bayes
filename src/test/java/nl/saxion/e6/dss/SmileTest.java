package nl.saxion.e6.dss;


import smile.Network;

public class SmileTest {
    public static void main(String[] args) {
        System.setProperty("jsmile.native.library", "E:\\Projects\\Saxion\\E6\\E6-dss\\e6-dsstest\\wildfly-test\\jsmile.dll");
//        System.out.println("Insert your licensing key below.");
        // License issued by BayesFusion Licensing Server
        // This code must be executed before any other jSMILE object is created

        // Read from wildfly config folder
//        String fileName = System.getProperty("jboss.server.config.dir") + "/my.properties";
//        try(FileInputStream fis = new FileInputStream(fileName)) {
//            properties.load(fis);
//        }
        var license = new smile.License(
                "SMILE LICENSE e821b7ca b87f8415 0878ad26 " +
                        "THIS IS AN ACADEMIC LICENSE AND CAN BE USED " +
                        "SOLELY FOR ACADEMIC RESEARCH AND TEACHING, " +
                        "AS DEFINED IN THE BAYESFUSION ACADEMIC " +
                        "SOFTWARE LICENSING AGREEMENT. " +
                        "Serial #: egt6a53q2wku3nfpkirutm6gq " +
                        "Issued for: Jaap Reitsma (jaap.reitsma@gmail.com) " +
                        "Academic institution: Saxion University of Applied Science " +
                        "Valid until: 2025-12-19 " +
                        "Issued by BayesFusion activation server",
                new byte[]{
                        -95, 91, 114, -52, -106, -31, 113, 10, -119, 98, -109, -107, -5, -4, 82, 14,
                        -101, 21, 127, 126, 76, -50, -104, 34, 15, -86, -98, -43, -92, -38, -25, 78,
                        -15, 92, -18, -128, 21, 121, 78, -50, -18, -86, -62, 72, -44, -108, 28, 107,
                        88, 29, 50, -84, -22, 69, 56, 75, 60, 77, 102, 10, 125, -19, 104, 111
                }
        );
        Network net = new Network();
        net.readFile("data/VentureBN.xdsl");
        net.setEvidence("Forecast", "Moderate");
        net.updateBeliefs();
        double[] beliefs = net.getNodeValue("Success");
        for (int i = 0; i < beliefs.length; i++) {
            System.out.println(net.getOutcomeId("Success", i) + " = " + beliefs[i]);
        }

    }
}

