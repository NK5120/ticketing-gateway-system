package com.sit.common.lib.enums;

public enum TicketPriorityEnum {

    LOW("Low", 1, 72),
    MEDIUM("Medium", 2, 24),
    HIGH("High", 3, 4);

    private final String displayName;
    private final int severityLevel;
    private final int defaultSlaHours;

    TicketPriorityEnum(String displayName, int severityLevel, int defaultSlaHours) {
        this.displayName = displayName;
        this.severityLevel = severityLevel;
        this.defaultSlaHours = defaultSlaHours;
    }

    public String getDisplayName() {
        return displayName;
    }

    public int getSeverityLevel() {
        return severityLevel;
    }

    public int getDefaultSlaHours() {
        return defaultSlaHours;
    }

    /**
     * Checks if this priority is strictly higher than another priority.
     */
    public boolean isHigherThan(TicketPriorityEnum other) {
        return other != null && this.severityLevel > other.severityLevel;
    }
}

