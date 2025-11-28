package com.codereview.codereview.Controller;

import com.codereview.model.dto.request.ReviewRequest;
import com.codereview.model.dto.response.ApiResponse;
import com.codereview.model.dto.response.IssueResponse;
import com.codereview.model.dto.response.ReviewResponse;
import com.codereview.model.enums.ReviewStatus;
import com.codereview.service.review.CodeReviewService;
import com.codereview.service.review.ReviewCommentService;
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
 * Controller for code review operations
 * Manages review lifecycle, issue tracking, and review analysis
 */
@Slf4j
@RestController
@RequestMapping("/reviews")
@RequiredArgsConstructor
@Tag(name = "Reviews", description = "Code Review API")
public class ReviewController {

    private final CodeReviewService codeReviewService;
    private final ReviewCommentService reviewCommentService;

    /**
     * Trigger a manual code review for a pull request
     * 
     * @param request ReviewRequest containing PR details and options
     * @return ApiResponse with review details
     */
    @PostMapping
    @PreAuthorize("hasRole('USER')")
    @Operation(summary = "Trigger a code review", description = "Start a new code review for a pull request")
    public ResponseEntity<ApiResponse<ReviewResponse>> triggerReview(
            @Valid @RequestBody ReviewRequest request
    ) {
        log.info("Triggering review for PR #{} in repository {}", 
                request.getPrNumber(), request.getRepositoryId());

        ReviewResponse response = codeReviewService.triggerReview(request);
        
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Review initiated successfully", response));
    }

    /**
     * Get review details by ID
     * 
     * @param reviewId Review identifier
     * @return ApiResponse with complete review details
     */
    @GetMapping("/{reviewId}")
    @PreAuthorize("hasRole('USER')")
    @Operation(summary = "Get review details", description = "Retrieve detailed information about a specific review")
    public ResponseEntity<ApiResponse<ReviewResponse>> getReview(
            @Parameter(description = "Review ID") @PathVariable Long reviewId
    ) {
        log.info("Fetching review: {}", reviewId);

        ReviewResponse response = codeReviewService.getReviewById(reviewId);
        
        return ResponseEntity.ok(ApiResponse.success(response));
    }

    /**
     * Get all reviews for a specific pull request
     * 
     * @param pullRequestId Pull request identifier
     * @return ApiResponse with list of reviews
     */
    @GetMapping("/pull-request/{pullRequestId}")
    @PreAuthorize("hasRole('USER')")
    @Operation(summary = "Get reviews for a PR", description = "Get all reviews for a specific pull request")
    public ResponseEntity<ApiResponse<List<ReviewResponse>>> getReviewsByPullRequest(
            @Parameter(description = "Pull Request ID") @PathVariable Long pullRequestId
    ) {
        log.info("Fetching reviews for pull request: {}", pullRequestId);

        List<ReviewResponse> reviews = codeReviewService.getReviewsByPullRequest(pullRequestId);
        
        return ResponseEntity.ok(ApiResponse.success(reviews));
    }

    /**
     * Get all reviews for a repository with pagination
     * 
     * @param repositoryId Repository identifier
     * @param pageable Pagination parameters
     * @return ApiResponse with paginated reviews
     */
    @GetMapping("/repository/{repositoryId}")
    @PreAuthorize("hasRole('USER')")
    @Operation(summary = "Get repository reviews", description = "Get all reviews for a repository with pagination")
    public ResponseEntity<ApiResponse<Page<ReviewResponse>>> getReviewsByRepository(
            @Parameter(description = "Repository ID") @PathVariable Long repositoryId,
            @PageableDefault(size = 20) Pageable pageable
    ) {
        log.info("Fetching reviews for repository: {} (page: {}, size: {})", 
                repositoryId, pageable.getPageNumber(), pageable.getPageSize());

        Page<ReviewResponse> reviews = codeReviewService.getReviewsByRepository(repositoryId, pageable);
        
        return ResponseEntity.ok(ApiResponse.success(reviews));
    }

    /**
     * Get reviews by status
     * 
     * @param status Review status filter
     * @param pageable Pagination parameters
     * @return ApiResponse with paginated reviews
     */
    @GetMapping("/status/{status}")
    @PreAuthorize("hasRole('USER')")
    @Operation(summary = "Get reviews by status", description = "Get all reviews with specific status")
    public ResponseEntity<ApiResponse<Page<ReviewResponse>>> getReviewsByStatus(
            @Parameter(description = "Review Status") @PathVariable ReviewStatus status,
            @PageableDefault(size = 20) Pageable pageable
    ) {
        log.info("Fetching reviews with status: {}", status);

        Page<ReviewResponse> reviews = codeReviewService.getReviewsByStatus(status, pageable);
        
        return ResponseEntity.ok(ApiResponse.success(reviews));
    }

    /**
     * Get all issues found in a review
     * 
     * @param reviewId Review identifier
     * @return ApiResponse with list of issues
     */
    @GetMapping("/{reviewId}/issues")
    @PreAuthorize("hasRole('USER')")
    @Operation(summary = "Get review issues", description = "Get all issues found in a review")
    public ResponseEntity<ApiResponse<List<IssueResponse>>> getReviewIssues(
            @Parameter(description = "Review ID") @PathVariable Long reviewId
    ) {
        log.info("Fetching issues for review: {}", reviewId);

        List<IssueResponse> issues = reviewCommentService.getIssuesByReview(reviewId);
        
        return ResponseEntity.ok(ApiResponse.success(issues));
    }

    /**
     * Get unresolved issues for a review
     * 
     * @param reviewId Review identifier
     * @return ApiResponse with list of unresolved issues
     */
    @GetMapping("/{reviewId}/issues/unresolved")
    @PreAuthorize("hasRole('USER')")
    @Operation(summary = "Get unresolved issues", description = "Get all unresolved issues for a review")
    public ResponseEntity<ApiResponse<List<IssueResponse>>> getUnresolvedIssues(
            @Parameter(description = "Review ID") @PathVariable Long reviewId
    ) {
        log.info("Fetching unresolved issues for review: {}", reviewId);

        List<IssueResponse> issues = reviewCommentService.getUnresolvedIssues(reviewId);
        
        return ResponseEntity.ok(ApiResponse.success(issues));
    }

    /**
     * Mark an issue as resolved
     * 
     * @param issueId Issue identifier
     * @return ApiResponse confirming resolution
     */
    @PatchMapping("/issues/{issueId}/resolve")
    @PreAuthorize("hasRole('USER')")
    @Operation(summary = "Resolve an issue", description = "Mark a review issue as resolved")
    public ResponseEntity<ApiResponse<String>> resolveIssue(
            @Parameter(description = "Issue ID") @PathVariable Long issueId
    ) {
        log.info("Resolving issue: {}", issueId);

        reviewCommentService.resolveIssue(issueId);
        
        return ResponseEntity.ok(ApiResponse.success("Issue resolved successfully"));
    }

    /**
     * Re-run an existing review
     * 
     * @param reviewId Review identifier
     * @return ApiResponse with new review details
     */
    @PostMapping("/{reviewId}/rerun")
    @PreAuthorize("hasRole('USER')")
    @Operation(summary = "Re-run review", description = "Re-run an existing review")
    public ResponseEntity<ApiResponse<ReviewResponse>> rerunReview(
            @Parameter(description = "Review ID") @PathVariable Long reviewId
    ) {
        log.info("Re-running review: {}", reviewId);

        ReviewResponse response = codeReviewService.rerunReview(reviewId);
        
        return ResponseEntity.ok(ApiResponse.success("Review re-run initiated", response));
    }

    /**
     * Cancel a running review
     * 
     * @param reviewId Review identifier
     * @return ApiResponse confirming cancellation
     */
    @PostMapping("/{reviewId}/cancel")
    @PreAuthorize("hasRole('USER')")
    @Operation(summary = "Cancel review", description = "Cancel a running review")
    public ResponseEntity<ApiResponse<String>> cancelReview(
            @Parameter(description = "Review ID") @PathVariable Long reviewId
    ) {
        log.info("Cancelling review: {}", reviewId);

        codeReviewService.cancelReview(reviewId);
        
        return ResponseEntity.ok(ApiResponse.success("Review cancelled successfully"));
    }

    /**
     * Get review summary statistics
     * 
     * @param reviewId Review identifier
     * @return ApiResponse with review statistics
     */
    @GetMapping("/{reviewId}/summary")
    @PreAuthorize("hasRole('USER')")
    @Operation(summary = "Get review summary", description = "Get summary statistics for a review")
    public ResponseEntity<ApiResponse<ReviewSummary>> getReviewSummary(
            @Parameter(description = "Review ID") @PathVariable Long reviewId
    ) {
        log.info("Fetching summary for review: {}", reviewId);

        ReviewSummary summary = codeReviewService.getReviewSummary(reviewId);
        
        return ResponseEntity.ok(ApiResponse.success(summary));
    }

    /**
     * Delete a review (Admin only)
     * 
     * @param reviewId Review identifier
     * @return ApiResponse confirming deletion
     */
    @DeleteMapping("/{reviewId}")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Delete review", description = "Delete a review and all associated data")
    public ResponseEntity<ApiResponse<String>> deleteReview(
            @Parameter(description = "Review ID") @PathVariable Long reviewId
    ) {
        log.info("Deleting review: {}", reviewId);

        codeReviewService.deleteReview(reviewId);
        
        return ResponseEntity.ok(ApiResponse.success("Review deleted successfully"));
    }
}

// ============================================================================
// Supporting DTO - ReviewSummary
// ============================================================================

@lombok.Data
@lombok.Builder
@lombok.NoArgsConstructor
@lombok.AllArgsConstructor
class ReviewSummary {
    private Long reviewId;
    private Integer totalIssues;
    private Integer criticalIssues;
    private Integer resolvedIssues;
    private Double qualityScore;
    private Long durationMs;
    private ReviewStatus status;
}
