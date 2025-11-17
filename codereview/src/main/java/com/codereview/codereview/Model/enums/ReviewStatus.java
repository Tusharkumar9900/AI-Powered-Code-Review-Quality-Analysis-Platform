package com.codereview.codereview.Model.enums;

public enum ReviewStatus {
      PENDING("Pending"),
    IN_PROGRESS("In Progress"),
    COMPLETED("Completed"),
    APPROVED("Approved"),
    CHANGES_REQUESTED("Changes Requested"),
    FAILED("Failed");

    private final String displayName;

    ReviewStatus(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }
}
