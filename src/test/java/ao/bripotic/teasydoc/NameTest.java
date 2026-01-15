package ao.bripotic.teasydoc;

import ao.bripotic.teasydoc.annotation.*;
import ao.bripotic.teasydoc.core.LogHelper;
import ao.bripotic.teasydoc.example.InvalidNameException;
import ao.bripotic.teasydoc.example.Name;
import org.junit.jupiter.api.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

@TestDetails(
        type = TestType.UNIT,
        layer = Layer.DOMAIN,
        description = "UT - [Name] - Creation and Validation",
        startedIn = "2025-11-06 21:12",
        endedIn = "2025-11-06 22:31",
        writer = "Victor Armando"
)
@Requirement(
        code = "RF-001",
        doc = @Documentation(ref = "RD-001", version = "1-2025"),
        description = "System should allow to register a person with valid name to guarantee consistency."
)
class NameTest {

    private static final int MAX_LENGTH = 50;

    @Rule(code = "RN-001", description = "Name is required and cannot be null or blank.")
    private Rule RN_1;

    @Rule(code = "RN-002", description = "Name cannot exceed 50 characters.")
    private Rule RN_2;

    @Rule(code = "RN-003", description = "Name cannot contain invalid characters.")
    private Rule RN_3;

//    @Test
    @Scenario(
            code = "TS-001",
            type = Scenario.Type.POSITIVE,
            title = "Create a valid name",
            cases = @Case(
                    code = "CT-001",
                    type = Case.Type.FUNCTIONAL,
                    input = "Valid name",
                    expectedResult = "Success",
                    rules = {
                            @Rule(code = "RN-001"),
                            @Rule(code = "RN-002"),
                            @Rule(code = "RN-003")
                    }
            )
    )
    @DisplayName("Should create name successfully when input is valid")
    @ParameterizedTest(name = "Should create name successfully when input is: {0}")
    @ValueSource(strings = {"Victor", "Ed-Joi", "E'bar", "Bílmo", "São", "Carlos José", "Mària"})
    void givenValidName_whenCreateName_thenCreateSuccessfully(String validName) {
        LogHelper.log("[Teasydoc] Starting validation for a valid name input.");
//        String validName = "Victor Armando";

        LogHelper.log("[Teasydoc] Attempting to create Name object with value: " + validName);
        Name name = Name.valueOf(validName);

        LogHelper.log("[Teasydoc] Assertion: Checking if created name matches input.");
        assertEquals(validName, name.toString());
        LogHelper.log("[Teasydoc] Success: Name created and validated.");
    }

    @Test
    @Scenario(
            code = "TS-002",
            type = Scenario.Type.NEGATIVE,
            title = "Create null or blank name",
            cases = {
                    @Case(
                            code = "CT-002",
                            type = Case.Type.ERROR,
                            input = "Null name",
                            expectedResult = "Exception: name is required!",
                            rules = @Rule(code = "RN-001")
                    ),
                    @Case(
                            code = "CT-003",
                            type = Case.Type.ERROR,
                            input = "Blank name",
                            expectedResult = "Exception: name is required!",
                            rules = @Rule(code = "RN-001")
                    )
            }
    )
    void givenNullOrBlankName_whenCreateName_thenInvalidNameExceptionMustBeThrown() {
        LogHelper.log("[Teasydoc] Testing negative scenario: Null name.");
        assertThrows(InvalidNameException.class, () -> Name.valueOf(null));
        LogHelper.log("[Teasydoc] Verified: Null input throws InvalidNameException.");

        LogHelper.log("[Teasydoc] Testing negative scenario: Blank name.");
        assertThrows(InvalidNameException.class, () -> Name.valueOf("   "));
        LogHelper.log("[Teasydoc] Verified: Blank input throws InvalidNameException.");
    }

    @Test
    @Scenario(
            code = "TS-003",
            type = Scenario.Type.NEGATIVE,
            title = "Create name with exceeded length",
            cases = @Case(
                    code = "CT-004",
                    type = Case.Type.ERROR,
                    input = "String with 51 chars",
                    expectedResult = "Exception: name cannot exceed 50 characters!",
                    rules = @Rule(code = "RN-002")
            )
    )
    @DisplayName("Should throw InvalidNameException when name exceeds max length")
    void givenOverlyLongName_whenCreateName_thenInvalidNameExceptionMustBeThrown() {
        String longName = "A".repeat(MAX_LENGTH + 1);
        LogHelper.log("[Teasydoc] Testing name with " + longName.length() + " characters.");

        String expectedMessage = "Name cannot exceed 50 chars. Current: %d!".formatted(longName.length());

        LogHelper.log("[Teasydoc] Executing Name.valueOf and catching exception.");
        InvalidNameException exception = assertThrows(InvalidNameException.class, () -> Name.valueOf(longName));

        LogHelper.log("[Teasydoc] Validating exception message.");
        assertEquals(expectedMessage, exception.getMessage());
    }

    @Test
    @Scenario(
            code = "TS-004",
            type = Scenario.Type.NEGATIVE,
            title = "Create name with invalid characters",
            cases = @Case(
                    code = "CT-005",
                    type = Case.Type.ERROR,
                    input = "String with symbols like @#$",
                    expectedResult = "Exception: Name contains invalid characters!",
                    rules = @Rule(code = "RN-003")
            )
    )
    void givenInvalidCharacters_whenCreateName_thenInvalidNameExceptionMustBeThrown() {
        LogHelper.log("[Teasydoc] Testing input with special characters.");
        String invalidInput = "Victor@123";

        LogHelper.log("[Teasydoc] Attempting creation with: " + invalidInput);
        assertThrows(InvalidNameException.class, () -> Name.valueOf(invalidInput));
        LogHelper.log("[Teasydoc] Verified: Invalid characters blocked correctly.");
    }

    @Test
    @Scenario(
            code = "TS-005",
            type = Scenario.Type.NEGATIVE,
            title = "Abort test if environment not ready",
            cases = @Case(
                    code = "CT-006",
                    type = Case.Type.ERROR,
                    input = "Environment check",
                    expectedResult = "Test aborted",
                    rules = @Rule(code = "RN-001")
            )
    )
    void givenEnvironmentNotReady_whenCreateName_thenAbortTest() {
        LogHelper.log("[Teasydoc] Checking system environment status...");
        boolean environmentReady = false;

        LogHelper.log("[Teasydoc] Assumption failed. Triggering Junit Abort.");
        Assumptions.assumeTrue(environmentReady, "Environment not ready, aborting test");

        // This won't be logged because the test stops above
        Name.valueOf("Victor");
    }
}