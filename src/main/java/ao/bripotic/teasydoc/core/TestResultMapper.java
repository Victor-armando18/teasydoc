package ao.bripotic.teasydoc.core;

import java.util.*;
import java.util.concurrent.atomic.AtomicReference;
import java.util.stream.Stream;

import static java.util.Comparator.*;
import static java.util.Comparator.nullsLast;

public final class TestResultMapper {

    private final Map<String, List<TestResult>> groupedResults = new TreeMap<>(naturalOrder());
    private final Map<String, TestResult> results;

    private TestResultMapper(Map<String, TestResult> results) {
        this.results = results;
        groupAndOrder();
    }

    public static TestResultMapper of(Map<String, TestResult> results) {
        return new TestResultMapper(results);
    }

    private void groupAndOrder() {
        Collection<TestResult> listOfResult = Collections.unmodifiableCollection(results.values());
        for (TestResult result : listOfResult)
            groupedResults.computeIfAbsent(result.requirementCode(), k -> new ArrayList<>()).add(result);
        groupedResults.values().forEach(this::sort);
    }

    private void sort(List<TestResult> list) {
        list.sort(comparing(TestResult::cleanedRequirementCode, nullsLast(String::compareTo))
                .thenComparing(TestResult::caseCode, nullsLast(String::compareTo))
        );
    }

    public Collection<TestResult> getListOfGroupedResults() {
        return results.values();
    }

    public Stream<TestResult> getStreamOfGroupedResults() {
        return groupedResults.values().stream().flatMap(Collection::stream);
    }

    public List<TestResult> getFailedTestResultList() {
        Comparator<TestResult> byRequirementScenarioOrCaseCode = comparing(TestResult::requirementCode)
                .thenComparing(TestResult::scenarioCode)
                .thenComparing(TestResult::caseCode);

        return groupedResults.values()
                .stream()
                .flatMap(Collection::stream)
                .filter(TestResult::isFail)
                .sorted(byRequirementScenarioOrCaseCode)
                .toList();
    }

    public List<TestResult> getAbortedTestResultList() {
        Comparator<TestResult> byRequirementScenarioOrCaseCode = Comparator
                .comparing(TestResult::requirementCode)
                .thenComparing(TestResult::scenarioCode)
                .thenComparing(TestResult::caseCode);

        return groupedResults.values()
                .stream()
                .flatMap(Collection::stream)
                .filter(TestResult::isAborted)
                .sorted(byRequirementScenarioOrCaseCode)
                .toList();
    }

    public Set<String> getSetOfKeys() {
        return groupedResults.keySet();
    }

    public Set<Map.Entry<String, List<TestResult>>> getSetOfMappedResults() {
        return groupedResults.entrySet();
    }

    public Map<String, List<TestResult>> getGroupedResults() {
        return groupedResults;
    }
}