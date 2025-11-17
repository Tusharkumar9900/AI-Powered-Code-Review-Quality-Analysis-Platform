package com.codereview.codereview.Model.enums;

public enum IssueType {
     BUG("Bug"),
    VULNERABILITY("Vulnerability"),
    CODE_SMELL("Code Smell"),
    SECURITY_HOTSPOT("Security Hotspot"),
    PERFORMANCE("Performance"),
    MAINTAINABILITY("Maintainability"),
    STYLE("Style"),
    DOCUMENTATION("Documentation"),
    BEST_PRACTICE("Best Practice"),
    DUPLICATION("Code Duplication"),
    COMPLEXITY("Complexity"),
    TEST_COVERAGE("Test Coverage");

    private final String displayName;

    IssueType(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }
}
