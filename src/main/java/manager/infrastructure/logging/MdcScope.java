package manager.infrastructure.logging;

import org.slf4j.MDC;

public final class MdcScope {

    public static final class Handle implements AutoCloseable {
        private final String key;

        private Handle(String key) {
            this.key = key;
        }

        @Override
        public void close() {
            MDC.remove(key);
        }
    }

    private MdcScope() {
    }

    public static Handle put(String key, String value) {
        if (value != null) {
            MDC.put(key, value);
        }
        return new Handle(key);
    }
}
