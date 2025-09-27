package nl.saxion.e6.dss.web.util;

import jakarta.faces.context.FacesContext;
import nl.saxion.e6.dss.utils.ExceptionUtil;
import org.omnifaces.util.Faces;
import org.omnifaces.util.Messages;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.Iterator;
import java.util.Optional;
import java.util.ResourceBundle;


/**
 * Utility class for JSF in CDI + CODI environment.
 */
public class FacesUtils {
    private static final Logger logger = LoggerFactory.getLogger(FacesUtils.class);

    public static String findLabel(String bundleName, String keyname) {
        return Faces.getResourceBundle(bundleName).getString(keyname);
    }

    public static void logError(String msg, Exception e, Logger logger) {
        String message = String.join("\n\t", ExceptionUtil.unwindException(msg, e));
        if (logger == null) {
            System.err.println(message);
            if (e instanceof RuntimeException) {
                e.printStackTrace();
            }

        } else {
            if (e instanceof RuntimeException) {
                logger.error(message, e);
            } else {
                logger.error(message);
            }
        }
    }

    public static void addFlashError(String msg, String clientId, Exception e, Logger logger) {
        logError(msg, e, logger);
        Messages.addFlashError(clientId, ExceptionUtil.unwindExceptionLocalized(msg, e));
        Faces.validationFailed();
    }

    public static void addError(String msg, String clientId, Exception e, Logger logger) {
        logError(msg, e, logger);
        Messages.addError(clientId, ExceptionUtil.unwindExceptionLocalized(msg, e));
        Faces.validationFailed();
    }

    public static void addError(String msg, Exception e, Logger logger) {
        addError(msg, null, e, logger);
    }

    public static void addFlashError(String msg, Exception e, Logger logger) {
        addFlashError(msg, null, e, logger);
    }

    protected static boolean isClientIdPrefixed(String clientId, String... matchParts) {
        boolean isMatch = true;
        String[] parts = clientId.split(":");
        if (parts.length < matchParts.length) {
            isMatch = false;
        } else {
            for (int ix = 0; ix < matchParts.length; ix++) {
                if (!parts[ix].equals(matchParts[ix])) {
                    isMatch = false;
                    break;
                }
            }
        }
        return isMatch;
    }

    public static boolean isMessageBufferEmpty(String clientPrefix) {
        if (clientPrefix == null) {
            return Messages.isGlobalEmpty();
        }
        boolean isEmpty = true;
        Iterator<String> cid = FacesContext.getCurrentInstance().getClientIdsWithMessages();
        while (isEmpty && cid.hasNext()) {
            String clientId = cid.next();
            // global messages have clientId == null
            if (clientId != null && clientId.startsWith(clientPrefix)) {
                isEmpty = Messages.isEmpty(clientId);
            }
        }
        return isEmpty;
    }

    public static void dumpMessages() {
        FacesContext.getCurrentInstance().getClientIdsWithMessages().forEachRemaining((cid) -> {
            logger.debug("ClientId: " + cid);
        });
    }

    /**
     * Returns the value belonging to the resource bundle of the module.
     * The bundle is checked first for {key}_{moduleCode} and then for {key}.
     *
     * @param modrb  The resource bundle to use
     * @param suffix The suffix to check.
     * @param key    The key to use.
     * @return The value belonging to the key or null if not found.
     */
    public static Optional<String> lookupValue(ResourceBundle modrb, String suffix, String key) {
        String value = null;
        String suffixedKey = key + "_" + suffix;
        if (modrb != null) {
            if (modrb.containsKey(suffixedKey)) {
                value = modrb.getString(suffixedKey);
            } else if (modrb.containsKey(key)) {
                value = modrb.getString(key);
            }
        }
        return Optional.ofNullable(value);
    }

}
