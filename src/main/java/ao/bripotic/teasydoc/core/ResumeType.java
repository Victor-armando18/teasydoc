package ao.bripotic.teasydoc.core;

public enum ResumeType {
    EXECUTIVE("## 📊 Executive Resume"), TABLE("## 📊 Table Resume");

    private final String value;

    ResumeType(String value) { this.value = value; }

    @Override
    public String toString() { return value; }
}