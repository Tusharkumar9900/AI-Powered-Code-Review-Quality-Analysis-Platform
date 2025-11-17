package com.codereview.codereview.Model.dto.request;

import org.antlr.v4.runtime.misc.NotNull;

import com.codereview.codereview.Model.enums.IssueType;
import com.codereview.codereview.Model.enums.Severity;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;



@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RuleCreationRequest {
     private Long repositoryId;

    // @NotBlank
    private String ruleKey;

    // @NotBlank
    private String name;

    // @NotBlank
    private String description;

    @NotNull
    private IssueType issueType;

    @NotNull
    private Severity severity;

    // @NotBlank
    private String language;

    // @NotBlank
    private String pattern;

    // @NotBlank
    private String patternType;

    private String fixTemplate;

    private String examples;

    private Boolean isGlobal = false;

    private Integer executionOrder = 100;

    private String tags;
}
