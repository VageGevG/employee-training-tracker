package com.example.trainingtracker.domain.enums;

public enum TrainingStatus {
    ASSIGNED("Assigned"),
    IN_PROGRESS("In Progress"),
    COMPLETED("Completed"),
    OVERDUE("Overdue");

    private final String label;

    TrainingStatus(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }
}
