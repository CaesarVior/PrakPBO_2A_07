package com.fintrack.model;

/**
 * Value object representing a computed financial insight.
 */
public class Insight {
    public enum Severity {
        POSITIVE, INFO, WARNING
    }

    private final String title;
    private final String message;
    private final Severity severity;

    public Insight(String title, String message, Severity severity) {
        this.title = title;
        this.message = message;
        this.severity = severity;
    }

    public String getTitle() {
        return title;
    }

    public String getMessage() {
        return message;
    }

    public Severity getSeverity() {
        return severity;
    }
}
