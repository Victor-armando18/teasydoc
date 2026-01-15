package ao.bripotic.teasydoc.core;

import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.Properties;

public final class TeasydocConfig {
    private static final Properties props = new Properties();
    private static final String FILE_NAME = "teasydoc.properties";

    static {
        try (InputStream is = Files.newInputStream(Paths.get(FILE_NAME))) {
            props.load(is);
        } catch (Exception e) {
            System.out.println("[Teasydoc] Info: properties file not found, using defaults.");
        }
    }

    public static String getOutputDir() {
        return props.getProperty("teasydoc.output.dir", "docs/");
    }

    public static String getProjectName() {
        return props.getProperty("teasydoc.project.name", "Teasydoc Report");
    }

    public static boolean shouldGenerateJson() {
        return Boolean.parseBoolean(props.getProperty("teasydoc.formats.json", "true"));
    }

    public static boolean shouldGenerateHtml() {
        return Boolean.parseBoolean(props.getProperty("teasydoc.formats.html", "true"));
    }
}