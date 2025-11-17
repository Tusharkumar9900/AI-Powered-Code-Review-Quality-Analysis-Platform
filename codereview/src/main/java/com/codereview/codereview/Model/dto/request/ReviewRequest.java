package com.codereview.codereview.Model.dto.request;

import java.util.List;

import org.antlr.v4.runtime.misc.NotNull;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ReviewRequest {
     @NotNull
    private Long repositoryId;

    @NotNull
    private Integer prNumber;

    private Boolean forceReview = false;

    private List<String> specificFiles;

    private List<String> enabledAnalyzers;

    private Boolean postComments = true;

    private Boolean runMLAnalysis = true;

    private Boolean runSecurityScan = true;

    private Boolean runSonarQube = false;
}
