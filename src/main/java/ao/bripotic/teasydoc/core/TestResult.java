package ao.bripotic.teasydoc.core;

import org.junit.platform.engine.TestExecutionResult;

import java.util.Objects;

public record TestResult(String requirementCode
        , String scenarioCode
        , String caseCode
        , String ruleCode
        , TestExecutionResult.Status resultStatus
        , Long duration
        , String description
        , String error) {

    public String status() {
        return switch (resultStatus) {
            case SUCCESSFUL -> Status.PASSED.value;
            case FAILED -> Status.FAILED.value;
            case ABORTED -> Status.ABORTED.value;
        };
    }

    public String cleanedRequirementCode() {
        return requirementCode.split(" - ")[0];
    }

    public boolean isFail() { return Objects.equals(Status.FAILED.value, status()); }

    public boolean isAborted() { return Objects.equals(Status.ABORTED.value, status()); }

    public enum Status {
        PASSED("PASSED"), FAILED("FAILED"), ABORTED("ABORTED");

        private final String value;

        Status(String value) { this.value = value; }

        @Override public String toString() { return value; }
    }

}