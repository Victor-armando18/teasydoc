package ao.bripotic.teasydoc.core;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

public final class LogHelper {
    private static final ThreadLocal<List<String>> testLogs = ThreadLocal.withInitial(ArrayList::new);
    private static final DateTimeFormatter timeFormatter = DateTimeFormatter.ofPattern("HH:mm:ss.SSS");

    public static void log(String message) {
        String timestamp = LocalDateTime.now().format(timeFormatter);
        String logEntry = String.format("[%s] %s", timestamp, message);
        testLogs.get().add(logEntry);
        System.out.println(logEntry);
    }

    public static List<String> getLogs() {
        return new ArrayList<>(testLogs.get());
    }

    public static void clear() {
        testLogs.remove();
    }
}