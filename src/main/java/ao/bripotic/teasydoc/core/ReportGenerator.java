package ao.bripotic.teasydoc.core;

import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.nio.charset.StandardCharsets;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Collection;
import java.util.List;
import java.util.Locale;
import java.util.Map;

public abstract class ReportGenerator {

    protected TestsResultStatistic statistic;
    protected TestResultMapper mapOfTestResultList;
    protected PrintWriter out;

    public void export(Map<String, TestResult> results) {
        generate(fileName(), results);
    }

    private void generate(String fileName, Map<String, TestResult> results) {
        try {
            File outPutDir = new File("docs/");
            if (!outPutDir.exists()) {
                boolean created = outPutDir.mkdir();
                System.out.println(created? "\nPath: "+outPutDir.getAbsolutePath()+" created!" : "Path not created!" );
            }
            File file = new File("docs/%s".formatted(fileName));
            out = new PrintWriter(new FileWriter(file, StandardCharsets.UTF_8));
            mapOfTestResultList = TestResultMapper.of(results);
            generateReportHeaderInfo();
            generateSummary();
            generateResume(ResumeType.EXECUTIVE, results.values());
            generateFailureSummary();
            generateTables();
            out.flush();
            System.out.println("[Teasydoc] Final tests result:");
            results.forEach(this::print);
            System.out.printf("\n[Teasydoc] Report generated in: %s\n", file.getAbsolutePath());
        } catch (IOException e) { System.err.printf("[Teasydoc] Error generating report: %s\n", e.getMessage()); }
        finally { out.close(); }
    }

    private void print(String name, TestResult result) {
        System.out.printf("%s -> %s\n", name, result.status());
    }

    protected abstract String fileName();

    protected abstract void generateReportHeaderInfo();

    private void generateTables() {
        mapOfTestResultList.getSetOfMappedResults().forEach(this::generateTable);
    }

    protected abstract void generateTableHeader();

    protected abstract void generateTable(Map.Entry<String, List<TestResult>> resultMap);

    protected void generateTableLines(Map.Entry<String, List<TestResult>> resultMap) {
        resultMap.getValue().forEach(this::fillTableLine);
    }

    protected abstract void fillTableLine(TestResult result);
    protected abstract void generateSummary();
    protected abstract void generateResume(ResumeType type, Collection<TestResult> results);
    protected abstract void generateFailureSummary();

    protected String toAnchor(String value) {
        return "req-".concat(value).toLowerCase(Locale.ROOT)
                .replaceAll("[^a-z0-9\\s-]", "")
                .replaceAll("\\s+", "-")
                .replaceAll("[--]+","-")
                .trim()
                .toLowerCase(Locale.ROOT);
    }

}