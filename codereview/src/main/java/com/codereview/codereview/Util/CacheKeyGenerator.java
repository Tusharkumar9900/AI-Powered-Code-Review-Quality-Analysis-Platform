package com.codereview.codereview.Util;

import org.springframework.stereotype.Component;

@Component
public class CacheKeyGenerator {
     private static final String DELIMITER = ":";

    public String generateReviewKey(Long reviewId) {
        return "review" + DELIMITER + reviewId;
    }

    public String generatePullRequestKey(Long repositoryId, Integer prNumber) {
        return "pr" + DELIMITER + repositoryId + DELIMITER + prNumber;
    }

    public String generateRepositoryKey(Long repositoryId) {
        return "repository" + DELIMITER + repositoryId;
    }

    public String generateMetricsKey(Long repositoryId, String metricType) {
        return "metrics" + DELIMITER + repositoryId + DELIMITER + metricType;
    }

    public String generateAnalysisKey(Long pullRequestId, String analyzer) {
        return "analysis" + DELIMITER + pullRequestId + DELIMITER + analyzer;
    }

    public String generateUserKey(String username) {
        return "user" + DELIMITER + username;
    }

    public String generateRuleKey(Long repositoryId) {
        return "rules" + DELIMITER + repositoryId;
    }
}
