package ao.bripotic.teasydoc.example;

public final class InvalidNameException extends RuntimeException {
    public InvalidNameException(String message) {
        super(message);
    }
}