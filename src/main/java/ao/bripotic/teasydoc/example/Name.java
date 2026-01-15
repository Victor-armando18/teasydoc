package ao.bripotic.teasydoc.example;

import java.util.regex.Pattern;

import static java.lang.String.format;

public final class Name {

    private static final int MAX_LENGTH_ALLOWED = 50;
    private static final Pattern NAME_REGEX_PATTERN = Pattern.compile("^[a-zA-ZÀ-ÿ\\s'-|0-9]+$");
    private final String value;

    public Name(String value) { this.value = value; }

    public static Name valueOf(String value) {

        if (value == null || value.isBlank())
            throw new InvalidNameException("Name is mandatory!");

        value = value.trim();
        int requestedLengthName = value.length();

        if (!NAME_REGEX_PATTERN.matcher(value).matches())
            throw new InvalidNameException("Name '%s' contains invalid chars!".formatted(value));

        if (requestedLengthName > MAX_LENGTH_ALLOWED)
            throw new InvalidNameException(format(
                "Name cannot exceed %d chars. Current: %d!"
                , MAX_LENGTH_ALLOWED
                , requestedLengthName
            ));

        return new Name(value);
    }

    @Override
    public String toString() { return value; }

}