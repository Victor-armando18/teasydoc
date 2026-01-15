package ao.bripotic.teasydoc.main;

import ao.bripotic.teasydoc.annotation.Case;
import ao.bripotic.teasydoc.annotation.Requirement;
import ao.bripotic.teasydoc.annotation.Rule;
import ao.bripotic.teasydoc.annotation.Scenario;
import ao.bripotic.teasydoc.core.HtmlFormatReportGenerator;
import ao.bripotic.teasydoc.core.MarkdownFormatReportGenerator;
import ao.bripotic.teasydoc.core.ReportGenerator;
import ao.bripotic.teasydoc.core.TestResult;
import org.junit.platform.engine.TestExecutionResult;
import org.junit.platform.engine.support.descriptor.ClassSource;
import org.junit.platform.engine.support.descriptor.MethodSource;
import org.junit.platform.launcher.TestExecutionListener;
import org.junit.platform.launcher.TestIdentifier;
import org.junit.platform.launcher.TestPlan;

import java.lang.reflect.Method;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;
import java.util.stream.Stream;

public final class TeasydocInitializerListener implements TestExecutionListener {

    private final Map<String, TestResult> results = new LinkedHashMap<>();
    private final Map<String, Long> startTimes = new HashMap<>();
    //    private final ReportGenerator reportGenerator = new MarkdownFormatReportGenerator();
    private final ReportGenerator reportGenerator = new HtmlFormatReportGenerator();

    @Override
    public void executionStarted(TestIdentifier testIdentifier) {
        if (!testIdentifier.isTest()) return;
        startTimes.put(testIdentifier.getUniqueId(), System.currentTimeMillis());
        System.out.printf("\n[Teasydoc] Starting test of: %s\n", testIdentifier.getDisplayName());
    }

    @Override
    public void executionFinished(TestIdentifier testIdentifier, TestExecutionResult result) {
        if (!testIdentifier.isTest()) return;

        TestResult testResult = extractMetadata(testIdentifier, result);
        results.put(testIdentifier.getUniqueId(), testResult);

        System.out.printf("[Teasydoc] Result of: %s -> %s", testIdentifier.getDisplayName(), testResult.status());
    }

    @Override
    public void testPlanExecutionFinished(TestPlan testPlan) {
//        TestDocumentationInitializer.initialize();
        reportGenerator.export(results);
    }

    private TestResult extractMetadata(TestIdentifier testIdentifier, TestExecutionResult testResult) {

        Class<?> testClass = findTestClass(testIdentifier);
        String displayName = testIdentifier.getDisplayName();
        String thrownMessage = getThrownResultMessage(testResult);
        TestExecutionResult.Status status = testResult.getStatus();

        if (testClass == null)
            return new TestResult("-", "-", "-", "-",
                    status, 0L, displayName, thrownMessage);

        String methodName = resolveMethodName(testIdentifier);
        if (methodName == null)
            return new TestResult("-", "-", "-", "-",
                    status, 0L, displayName, thrownMessage);

        Long duration = getTestMethodExecutionTime(testIdentifier);
        Requirement requirement = testClass.getAnnotation(Requirement.class);
        Method method = Stream.of(testClass.getDeclaredMethods())
                .filter(m -> m.getName().equals(methodName))
                .findFirst()
                .orElse(null);

        Scenario scenario;
        String requirementCode = (requirement != null)
                ? String.format("%s - %s", requirement.code(), requirement.doc().ref())
                : "-";
        String scenarioCode = "-";
        String caseCode = "-";
        String scenarioTitle = "-";
        String rule = "-";

        if (method != null && (scenario = method.getAnnotation(Scenario.class)) != null) {
            scenarioCode = scenario.code();
            Case[] cases = scenario.cases();
            caseCode = Stream.of(cases).map(Case::code).collect(Collectors.joining(","));
            scenarioTitle = scenario.title();
            rule = Stream.of(cases).flatMap(u -> Stream.of(u.rules())).map(Rule::code).distinct().collect(Collectors.joining(","));
        }

        return new TestResult(
                requirementCode
                , scenarioCode
                , caseCode
                , rule
                , status
                , duration
                , "%s<br>Method:%s".formatted(scenarioTitle,displayName)
                , thrownMessage
        );
    }

    private Long getTestMethodExecutionTime(TestIdentifier method) {
        long end = System.currentTimeMillis();
        long start = startTimes.getOrDefault(method.getUniqueId(), end);
        return end-start;
    }

    private Class<?> findTestClass(TestIdentifier id) {
        Optional<String> className = id.getSource()
                .flatMap(source -> {
                    if (source instanceof MethodSource methodSource)
                        return Optional.of(methodSource.getClassName());
                    if (source instanceof ClassSource classSource)
                        return Optional.of(classSource.getClassName());
                    return Optional.empty();
                });
        Optional<? extends Class<?>> mappedClass = className.map(cn -> {
            try {
                return Class.forName(cn);
            } catch (ClassNotFoundException e) {
                System.err.printf("[Teasydoc] Class [%s] not found. \n", cn);
                return null;
            }
        });
        return mappedClass.orElse(null);
    }

    private String resolveMethodName(TestIdentifier id) {
        return id.getSource()
                .filter(MethodSource.class::isInstance)
                .map(MethodSource.class::cast)
                .map(MethodSource::getMethodName)
                .orElse(null);
    }



    private String getThrownResultMessage(TestExecutionResult result) {
        return result.getThrowable()
                .map(u -> u.getMessage().replace("\n", " ").replace("|", "/"))
                .orElse("-");
    }

}