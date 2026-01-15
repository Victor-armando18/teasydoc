package ao.bripotic.teasydoc.main;

import ao.bripotic.teasydoc.core.DocumentationGenerator;

import java.io.File;
import java.util.concurrent.atomic.AtomicBoolean;

public final class DocumentationGeneratorAutoRunner implements AutoCloseable {

    private static final AtomicBoolean executed = new AtomicBoolean(false);

    static {
        try{
            if (executed.compareAndSet(false, true)) {
                System.out.println("[Teasydoc] Initializing automatic documentation...");

                File testClassesDir = findTestClassesDir();
                if (testClassesDir.exists()) {
                    System.out.println("[Teasydoc] Test classes detect in: " + testClassesDir);
                    File outputDir = new File("docs");
                    DocumentationGenerator.generateFor(testClassesDir, outputDir);
                } else System.err.println("[Teasydoc] Tests directory not found.");
            }
        } catch (Throwable e) {
            System.err.println("[Teasydoc] Error detect during automatic running: " + e.getMessage());
        }
    }

    public DocumentationGeneratorAutoRunner() {}

    private static File findTestClassesDir() {
        File dir;

        // Location in a maven project
        dir = new File("target/test-classes");

        if (dir.exists()) return dir;

        // Location in a gradel project
        dir = new File("build/classes/java/test");

        if (dir.exists()) return dir;

        return new File(".");
    }

    @Override
    public void close() {}
}
