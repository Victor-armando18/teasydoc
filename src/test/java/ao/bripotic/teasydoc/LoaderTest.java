package ao.bripotic.teasydoc;

import org.junit.jupiter.api.Test;

import java.util.ServiceLoader;
import java.util.concurrent.atomic.AtomicInteger;

public class LoaderTest {

    //@Test
    void shouldLoadServiceFromMetaInf() {
        System.out.println("[Teasydoc] Starting loading SPI test...");
        ServiceLoader<AutoCloseable> loader = ServiceLoader.load(AutoCloseable.class);
        AtomicInteger count = new AtomicInteger();

        loader.stream().forEach(p -> {
            System.out.println("[Teasydoc] Provider: " + p.type());
            count.getAndIncrement();
        });

        if (count.get() > 0)
            System.out.println("[Teasydoc] SPI loaded with success ("+ count + " provider(s)).");
        else
            System.err.println("[Teasydoc] No provider found. Verify the file in META-INF/services");

        try {
            Class<?> aClass = Class.forName("ao.bripotic.teasydoc.main.DocumentationGeneratorAutoRunner");
            System.out.println("[Teasydoc] Class found in: " + aClass.getName());
        } catch (Throwable e) {
            System.err.println("[Teasydoc] Error loading SPI: " + e.getMessage());
        }
    }

}
