package ao.bripotic.teasydoc.main;

import java.util.ServiceLoader;
import java.util.concurrent.atomic.AtomicInteger;

public final class TestDocumentationInitializer {

    private static boolean initialized = false;

    static {
        initialize();
    }

    public static synchronized void initialize() {
        if (initialized) return;

        try {
            ServiceLoader<AutoCloseable> loader = ServiceLoader.load(AutoCloseable.class);
            AtomicInteger count = new AtomicInteger();

            for (AutoCloseable autoCloseable : loader) {
                System.out.println("[Teasydoc] Provider: " + autoCloseable.getClass().getSimpleName());
                count.getAndIncrement();
            }

            if (count.get() > 0)
                System.out.println("[Teasydoc] SPI loaded with success ("+ count + " provider(s)).");
            else
                System.err.println("[Teasydoc] No provider found. Verify the file in META-INF/services");

            initialized  = true;
        } catch (Throwable e) {
            System.err.println("[Teasydoc] Error loading SPI: " + e.getMessage());
        }
    }

    private TestDocumentationInitializer() {}

}