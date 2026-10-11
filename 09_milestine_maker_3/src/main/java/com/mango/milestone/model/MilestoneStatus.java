package com.mango.milestone.model;

public enum MilestoneStatus {
    TODO("준비 중"),
    IN_PROGRESS("진행 중"),
    COMPLETED("달성 완료");

    private final String label;

    MilestoneStatus(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }
}
