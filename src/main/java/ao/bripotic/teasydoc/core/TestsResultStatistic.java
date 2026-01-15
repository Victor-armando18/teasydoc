package ao.bripotic.teasydoc.core;

import java.util.Collection;
import java.util.Map;
import java.util.stream.Collectors;

public final class TestsResultStatistic {

    private final Map<String, Long> totalByStatus;
    private final Collection<TestResult> results;

    public TestsResultStatistic(Collection<TestResult> results) {
        this.results = results;
        totalByStatus = results.stream().collect(Collectors.groupingBy(TestResult::status, Collectors.counting()));
    }

    public long total() {
        return results.size();
    }

    public long passed() {
        return totalByStatus.getOrDefault(TestResult.Status.PASSED.toString(), 0L);
    }

    public long failed() {
        return totalByStatus.getOrDefault(TestResult.Status.FAILED.toString(), 0L);
    }

    public long aborted() {
        return totalByStatus.getOrDefault(TestResult.Status.ABORTED.toString(), 0L);
    }

    public double successRate() {
        long total = total();
        return (total > 0) ? ((passed() * 100.0) / total) : 0.0;
    }

}