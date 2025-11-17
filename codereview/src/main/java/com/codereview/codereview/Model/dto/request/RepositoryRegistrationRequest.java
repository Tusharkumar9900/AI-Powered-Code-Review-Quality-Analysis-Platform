package com.codereview.codereview.Model.dto.request;

import org.antlr.v4.runtime.misc.NotNull;

import com.codereview.codereview.Model.enums.VcsProvider;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;


/**
 * Request to register a repository
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RepositoryRegistrationRequest {
     @NotNull
    private VcsProvider provider;

    // @NotBlank
    private String providerId;

    // @NotBlank
    private String name;

    // @NotBlank
    private String fullName;

    private String description;

    // @NotBlank
    private String cloneUrl;

    private String defaultBranch = "main";

    private Boolean isPrivate = false;

    private Boolean configureWebhook = true;
}
