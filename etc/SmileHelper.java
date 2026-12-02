package smilehelper;

import java.io.FileInputStream;
import java.io.IOException;
import java.nio.file.FileSystems;
import java.util.Arrays;
import java.util.Properties;

/**
 * This class ensures the initialization of the jSMILE library.
 * It is placed in the module section of Wildfly to ensure it is loaded at most once.
 * The class loading is triggered by the loadLibrary method, to be called from the web application.
 *
 * The smile license key and the dll are read from the wildfly config folder.
 */
public class SmileHelper {
    static {
        // Read from wildfly config folder
        var configDir = System.getProperty("jboss.server.config.dir");
        var isWindows = System.getProperty("os.name").startsWith("Windows");
        var libName = isWindows ? "jsmile.dll" : "libjsmile.so"; // The latter is for Linux.
        var jsmilePath = FileSystems.getDefault().getPath(configDir, libName);
        System.out.printf("jsmile library path: %s\n", jsmilePath);
        // Perhaps a smarter way is possible by putting the library into the module. For now this works.
        System.setProperty("jsmile.native.library", jsmilePath.toString());
        // License issued by BayesFusion Licensing Server
        // This code must be executed before any other jSMILE object is created
        var props = new Properties();
        var jsmilePropsFilename = FileSystems.getDefault().getPath(configDir, "/jsmile.properties");
        try (FileInputStream fis = new FileInputStream(jsmilePropsFilename.toFile())) {
            props.load(fis);
            var keyString = props.getProperty("key");
            var keyBytes = Arrays.stream(props.getProperty("key").split(","))
                    .map(String::trim)
                    .map(Byte::parseByte)
                    .toList()
                    .toArray(new Byte[0]);
            byte[] key = new byte[keyBytes.length];
            for (int i = 0; i < keyBytes.length; i++) {
                key[i] = keyBytes[i];
            }
            new smile.License(props.getProperty("doc"), key);
        } catch (IOException e) {
            System.err.println("Error loading smile properties from wildfly config folder");
        }
    }

    public static void triggerSmileLibrary() {
        System.out.println("BayesLibrary is loaded");
    }
}