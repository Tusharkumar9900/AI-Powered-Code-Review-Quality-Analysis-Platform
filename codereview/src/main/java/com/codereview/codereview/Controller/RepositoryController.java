package com.codereview.codereview.Controller;


import com.codereview.model.dto.request.RepositoryRegistrationRequest;
import com.codereview.model.dto.response.ApiResponse;
import com.codereview.model.entity.Repository;
import com.codereview.service.github.GitHubService;
import com.codereview.service.gitlab.GitLabService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * Controller for repository management
 * Handles repository registration, configuration, and CRUD operations
 */
@Slf4j
@RestController
@RequestMapping("/repositories")
@RequiredArgsConstructor
@Tag(name = "Repositories", description = "Repository Management API")
public class RepositoryController {

    private final GitHubService gitHubService;
    private final GitLabService gitLabService;
    private final com.codereview.repository.postgres.RepositoryRepository repositoryRepository;

    /**
     * Register a new repository for code review
     * 
     * @param request RepositoryRegistrationRequest with repository details
     * @return ApiResponse with registered repository
     */
    @PostMapping
    @PreAuthorize("hasRole('USER')")
    @Operation(summary = "Register repository", description = "Register a new repository for code review")
    public ResponseEntity<ApiResponse<Repository>> registerRepository(
            @Valid @RequestBody RepositoryRegistrationRequest request
    ) {
        log.info("Registering repository: {} - Provider: {}", 
                request.getFullName(), request.getProvider());

        Repository repository;
        
        switch (request.getProvider()) {
            case GITHUB:
                repository = gitHubService.registerRepository(request);
                break;
            case GITLAB:
                repository = gitLabService.registerRepository(request);
                break;
            default:
                return ResponseEntity.badRequest()
                        .body(ApiResponse.error("Unsupported provider: " + request.getProvider()));
        }

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Repository registered successfully", repository));
    }

    /**
     * Get repository details by ID
     * 
     * @param repositoryId Repository identifier
     * @return ApiResponse with repository details
     */
    @GetMapping("/{repositoryId}")
    @PreAuthorize("hasRole('USER')")
    @Operation(summary = "Get repository", description = "Get repository details by ID")
    public ResponseEntity<ApiResponse<Repository>> getRepository(
            @Parameter(description = "Repository ID") @PathVariable Long repositoryId
    ) {
        log.info("Fetching repository: {}", repositoryId);

        Repository repository = repositoryRepository.findById(repositoryId)
                .orElseThrow(() -> new com.codereview.exception.ResourceNotFoundException(
                        "Repository", "id", repositoryId));

        return ResponseEntity.ok(ApiResponse.success(repository));
    }

    /**
     * Get all repositories for the current user
     * 
     * @param pageable Pagination parameters
     * @return ApiResponse with paginated repositories
     */
    @GetMapping
    @PreAuthorize("hasRole('USER')")
    @Operation(summary = "Get user repositories", description = "Get all repositories for the current user")
    public ResponseEntity<ApiResponse<Page<Repository>>> getUserRepositories(
            @PageableDefault(size = 20) Pageable pageable
    ) {
        // TODO: Get current user from security context
        Long userId = 1L; // Placeholder
        
        log.info("Fetching repositories for user: {}", userId);

        Page<Repository> repositories = repositoryRepository.findByOwnerId(userId, pageable);

        return ResponseEntity.ok(ApiResponse.success(repositories));
    }

    /**
     * Get all active repositories
     * 
     * @return ApiResponse with list of active repositories
     */
    @GetMapping("/active")
    @PreAuthorize("hasRole('USER')")
    @Operation(summary = "Get active repositories", description = "Get all active repositories")
    public ResponseEntity<ApiResponse<List<Repository>>> getActiveRepositories() {
        log.info("Fetching all active repositories");

        List<Repository> repositories = repositoryRepository.findByIsActiveTrue();

        return ResponseEntity.ok(ApiResponse.success(repositories));
    }

    /**
     * Search repositories by name
     * 
     * @param name Repository name to search
     * @return ApiResponse with matching repositories
     */
    @GetMapping("/search")
    @PreAuthorize("hasRole('USER')")
    @Operation(summary = "Search repositories", description = "Search repositories by name")
    public ResponseEntity<ApiResponse<List<Repository>>> searchRepositories(
            @Parameter(description = "Repository name") @RequestParam String name
    ) {
        log.info("Searching repositories with name: {}", name);

        // TODO: Implement search functionality
        List<Repository> repositories = List.of();

        return ResponseEntity.ok(ApiResponse.success(repositories));
    }

    /**
     * Update repository details
     * 
     * @param repositoryId Repository identifier
     * @param request Updated repository details
     * @return ApiResponse with updated repository
     */
    @PutMapping("/{repositoryId}")
    @PreAuthorize("hasRole('USER')")
    @Operation(summary = "Update repository", description = "Update repository settings")
    public ResponseEntity<ApiResponse<Repository>> updateRepository(
            @Parameter(description = "Repository ID") @PathVariable Long repositoryId,
            @Valid @RequestBody RepositoryRegistrationRequest request
    ) {
        log.info("Updating repository: {}", repositoryId);

        Repository repository = repositoryRepository.findById(repositoryId)
                .orElseThrow(() -> new com.codereview.exception.ResourceNotFoundException(
                        "Repository", "id", repositoryId));

        repository.setName(request.getName());
        repository.setDescription(request.getDescription());
        repository.setDefaultBranch(request.getDefaultBranch());

        Repository updated = repositoryRepository.save(repository);

        return ResponseEntity.ok(ApiResponse.success("Repository updated successfully", updated));
    }

    /**
     * Activate a repository for code review
     * 
     * @param repositoryId Repository identifier
     * @return ApiResponse confirming activation
     */
    @PostMapping("/{repositoryId}/activate")
    @PreAuthorize("hasRole('USER')")
    @Operation(summary = "Activate repository", description = "Activate code review for a repository")
    public ResponseEntity<ApiResponse<String>> activateRepository(
            @Parameter(description = "Repository ID") @PathVariable Long repositoryId
    ) {
        log.info("Activating repository: {}", repositoryId);

        Repository repository = repositoryRepository.findById(repositoryId)
                .orElseThrow(() -> new com.codereview.exception.ResourceNotFoundException(
                        "Repository", "id", repositoryId));

        repository.setIsActive(true);
        repositoryRepository.save(repository);

        return ResponseEntity.ok(ApiResponse.success("Repository activated successfully"));
    }

    /**
     * Deactivate a repository
     * 
     * @param repositoryId Repository identifier
     * @return ApiResponse confirming deactivation
     */
    @PostMapping("/{repositoryId}/deactivate")
    @PreAuthorize("hasRole('USER')")
    @Operation(summary = "Deactivate repository", description = "Deactivate code review for a repository")
    public ResponseEntity<ApiResponse<String>> deactivateRepository(
            @Parameter(description = "Repository ID") @PathVariable Long repositoryId
    ) {
        log.info("Deactivating repository: {}", repositoryId);

        Repository repository = repositoryRepository.findById(repositoryId)
                .orElseThrow(() -> new com.codereview.exception.ResourceNotFoundException(
                        "Repository", "id", repositoryId));

        repository.setIsActive(false);
        repositoryRepository.save(repository);

        return ResponseEntity.ok(ApiResponse.success("Repository deactivated successfully"));
    }

    /**
     * Configure webhook for a repository
     * 
     * @param repositoryId Repository identifier
     * @return ApiResponse confirming webhook configuration
     */
    @PostMapping("/{repositoryId}/webhook")
    @PreAuthorize("hasRole('USER')")
    @Operation(summary = "Configure webhook", description = "Set up webhook for a repository")
    public ResponseEntity<ApiResponse<String>> configureWebhook(
            @Parameter(description = "Repository ID") @PathVariable Long repositoryId
    ) {
        log.info("Configuring webhook for repository: {}", repositoryId);

        Repository repository = repositoryRepository.findById(repositoryId)
                .orElseThrow(() -> new com.codereview.exception.ResourceNotFoundException(
                        "Repository", "id", repositoryId));

        switch (repository.getProvider()) {
            case GITHUB:
                gitHubService.configureWebhook(repository);
                break;
            case GITLAB:
                gitLabService.configureWebhook(repository);
                break;
            default:
                return ResponseEntity.badRequest()
                        .body(ApiResponse.error("Unsupported provider"));
        }

        return ResponseEntity.ok(ApiResponse.success("Webhook configured successfully"));
    }

    /**
     * Remove webhook from a repository
     * 
     * @param repositoryId Repository identifier
     * @return ApiResponse confirming webhook removal
     */
    @DeleteMapping("/{repositoryId}/webhook")
    @PreAuthorize("hasRole('USER')")
    @Operation(summary = "Remove webhook", description = "Remove webhook from a repository")
    public ResponseEntity<ApiResponse<String>> removeWebhook(
            @Parameter(description = "Repository ID") @PathVariable Long repositoryId
    ) {
        log.info("Removing webhook for repository: {}", repositoryId);

        Repository repository = repositoryRepository.findById(repositoryId)
                .orElseThrow(() -> new com.codereview.exception.ResourceNotFoundException(
                        "Repository", "id", repositoryId));

        repository.setWebhookConfigured(false);
        repository.setWebhookId(null);
        repositoryRepository.save(repository);

        return ResponseEntity.ok(ApiResponse.success("Webhook removed successfully"));
    }

    /**
     * Get repository statistics
     * 
     * @param repositoryId Repository identifier
     * @return ApiResponse with repository statistics
     */
    @GetMapping("/{repositoryId}/stats")
    @PreAuthorize("hasRole('USER')")
    @Operation(summary = "Get repository stats", description = "Get statistics for a repository")
    public ResponseEntity<ApiResponse<RepositoryStats>> getRepositoryStats(
            @Parameter(description = "Repository ID") @PathVariable Long repositoryId
    ) {
        log.info("Fetching statistics for repository: {}", repositoryId);

        // TODO: Implement actual statistics calculation
        RepositoryStats stats = RepositoryStats.builder()
                .repositoryId(repositoryId)
                .totalPullRequests(0L)
                .totalReviews(0L)
                .averageQualityScore(0.0)
                .totalIssuesFound(0L)
                .build();

        return ResponseEntity.ok(ApiResponse.success(stats));
    }

    /**
     * Delete a repository (Admin only)
     * 
     * @param repositoryId Repository identifier
     * @return ApiResponse confirming deletion
     */
    @DeleteMapping("/{repositoryId}")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Delete repository", description = "Delete a repository from the system")
    public ResponseEntity<ApiResponse<String>> deleteRepository(
            @Parameter(description = "Repository ID") @PathVariable Long repositoryId
    ) {
        log.info("Deleting repository: {}", repositoryId);

        repositoryRepository.deleteById(repositoryId);

        return ResponseEntity.ok(ApiResponse.success("Repository deleted successfully"));
    }
}

// ============================================================================
// Supporting DTO - RepositoryStats
// ============================================================================

@lombok.Data
@lombok.Builder
@lombok.NoArgsConstructor
@lombok.AllArgsConstructor
class RepositoryStats {
    private Long repositoryId;
    private Long totalPullRequests;
    private Long totalReviews;
    private Double averageQualityScore;
    private Long totalIssuesFound;
}
