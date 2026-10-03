package manager.infrastructure.logging;

import ch.qos.logback.classic.spi.ILoggingEvent;
import ch.qos.logback.core.sift.AbstractDiscriminator;

/**
 * Maps {@code manager.<module>.*} logger names to {@code logs/app/<module>.log} file keys.
 */
public class AppModuleDiscriminator extends AbstractDiscriminator<ILoggingEvent> {

    private static final String KEY = "appModule";

    @Override
    public String getDiscriminatingValue(ILoggingEvent event) {
        String name = event.getLoggerName();
        if (name == null || !name.startsWith("manager.")) {
            return "other";
        }
        if (name.startsWith("manager.gateway")) {
            return "gateway";
        }
        if (name.startsWith("manager.device")) {
            return "device";
        }
        if (name.startsWith("manager.control")) {
            return "control";
        }
        if (name.startsWith("manager.state")) {
            return "state";
        }
        if (name.startsWith("manager.appliances")) {
            return "appliances";
        }
        if (name.startsWith("manager.infrastructure")) {
            return "infrastructure";
        }
        if (name.startsWith("manager.exception")) {
            return "exception";
        }
        return "other";
    }

    @Override
    public String getKey() {
        return KEY;
    }
}
