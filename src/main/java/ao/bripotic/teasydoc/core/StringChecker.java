package ao.bripotic.teasydoc.core;

public final class StringChecker {

    public static boolean isNullOrBlank(java.lang.String value) {
        return (value == null) || (value.isBlank());
    }

}