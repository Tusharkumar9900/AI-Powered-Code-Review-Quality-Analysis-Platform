package com.codereview.codereview.Model.enums;

public enum VcsProvider {
     GITHUB("GitHub"),
    GITLAB("GitLab"),
    BITBUCKET("Bitbucket");

    private final String displayName;

    VcsProvider(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }
}
