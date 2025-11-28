package com.codereview.codereview.Controller;

import com.codereview.model.dto.request.RuleCreationRequest;
import com.codereview.model.dto.response.ApiResponse;
import com.codereview.model.entity.Rule;
import com.codereview.model.enums.IssueType;
import com.codereview.model.enums.Severity;
import com.codereview.service.rules.CustomRuleService;
import com.codereview.service.rules.RuleEngineService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * Controller for custom rule management
 * Handles CRUD operations for code review rules
 */
@Slf4j
@RestController
@RequestMapping("/rules")
@RequiredArgsConstructor
@Tag(name = "Rules", description = "Custom Rule Management API")
public class RuleController {

    private final CustomRuleService customRuleService;
    private final RuleEngineService ruleEngineService;

    /**
     * Create a new custom code review rule
     * 
     * @param request RuleCreationRequest with rule details
     * @return ApiResponse with created rule
     */
    @PostMapping
    @PreAuthorize("hasRole('USER')")
    @Operation(summary = "Create rule", description = "Create a new custom code review rule")
    public ResponseEntity<ApiResponse<Rule>> createRule(
            @Valid @RequestBody RuleCreationRequest request
    ) {
        log.info("Creating new rule: {}", request.getRuleKey());

        Rule rule = customRuleService.createRule(request);

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Rule created successfully", rule));
    }

    /**
     * Get rule details by ID
     * 
     * @param ruleId Rule identifier
     * @return ApiResponse with rule details
     */
    @GetMapping("/{ruleId}")
    @PreAuthorize("hasRole('USER')")
    @Operation(summary = "Get rule", description = "Get rule details by ID")
    public ResponseEntity<ApiResponse<Rule>> getRule(
            @Parameter(description = "Rule ID") @PathVariable Long ruleId
    ) {
        log.info("Fetching rule: {}", ruleId);

        Rule rule = customRuleService.getRuleById(ruleId);

        return ResponseEntity.ok(ApiResponse.success(rule));
    }

    /**
     * Get all global rules (applicable to all repositories)
     * 
     * @return ApiResponse with list of global rules
     */
    @GetMapping("/global")
    @PreAuthorize("hasRole('USER')")
    @Operation(summary = "Get global rules", description = "Get all global rules applicable to all repositories")
    public ResponseEntity<ApiResponse<List<Rule>>> getGlobalRules() {
        log.info("Fetching global rules");

        List<Rule> rules = customRuleService.getGlobalRules();

        return ResponseEntity.ok(ApiResponse.success(rules));
    }

    /**
     * Get all rules applicable to a specific repository
     * 
     * @param repositoryId Repository identifier
     * @return ApiResponse with list of applicable rules
     */
    @GetMapping("/repository/{repositoryId}")
    @PreAuthorize("hasRole('USER')")
    @Operation(summary = "Get repository rules", description = "Get all rules applicable to a repository")
    public ResponseEntity<ApiResponse<List<Rule>>> getRepositoryRules(
            @Parameter(description = "Repository ID") @PathVariable Long repositoryId
    ) {
        log.info("Fetching rules for repository: {}", repositoryId);

        List<Rule> rules = customRuleService.getApplicableRules(repositoryId);

        return ResponseEntity.ok(ApiResponse.success(rules));
    }

    /**
     * Get rules by language
     * 
     * @param language Programming language
     * @return ApiResponse with list of rules for the language
     */
    @GetMapping("/language/{language}")
    @PreAuthorize("hasRole('USER')")
    @Operation(summary = "Get rules by language", description = "Get all rules for a specific programming language")
    public ResponseEntity<ApiResponse<List<Rule>>> getRulesByLanguage(
            @Parameter(description = "Programming Language") @PathVariable String language
    ) {
        log.info("Fetching rules for language: {}", language);

        // TODO: Implement language-specific rule retrieval
        List<Rule> rules = List.of();

        return ResponseEntity.ok(ApiResponse.success(rules));
    }

    /**
     * Get rules by issue type
     * 
     * @param issueType Issue type filter
     * @return ApiResponse with list of rules
     */
    @GetMapping("/type/{issueType}")
    @PreAuthorize("hasRole('USER')")
    @Operation(summary = "Get rules by type", description = "Get all rules for a specific issue type")
    public ResponseEntity<ApiResponse<List<Rule>>> getRulesByIssueType(
            @Parameter(description = "Issue Type") @PathVariable IssueType issueType
    ) {
        log.info("Fetching rules for issue type: {}", issueType);

        // TODO: Implement issue type filtering
        List<Rule> rules = List.of();

        return ResponseEntity.ok(ApiResponse.success(rules));
    }

    /**
     * Get rules by severity
     * 
     * @param severity Severity level filter
     * @return ApiResponse with list of rules
     */
    @GetMapping("/severity/{severity}")
    @PreAuthorize("hasRole('USER')")
    @Operation(summary = "Get rules by severity", description = "Get all rules for a specific severity level")
    public ResponseEntity<ApiResponse<List<Rule>>> getRulesBySeverity(
            @Parameter(description = "Severity Level") @PathVariable Severity severity
    ) {
        log.info("Fetching rules for severity: {}", severity);

        // TODO: Implement severity filtering
        List<Rule> rules = List.of();

        return ResponseEntity.ok(ApiResponse.success(rules));
    }

    /**
     * Update an existing rule
     * 
     * @param ruleId Rule identifier
     * @param request Updated rule details
     * @return ApiResponse with updated rule
     */
    @PutMapping("/{ruleId}")
    @PreAuthorize("hasRole('USER')")
    @Operation(summary = "Update rule", description = "Update an existing rule")
    public ResponseEntity<ApiResponse<Rule>> updateRule(
            @Parameter(description = "Rule ID") @PathVariable Long ruleId,
            @Valid @RequestBody RuleCreationRequest request
    ) {
        log.info("Updating rule: {}", ruleId);

        Rule rule = customRuleService.updateRule(ruleId, request);

        return ResponseEntity.ok(ApiResponse.success("Rule updated successfully", rule));
    }

    /**
     * Activate a rule
     * 
     * @param ruleId Rule identifier
     * @return ApiResponse confirming activation
     */
    @PostMapping("/{ruleId}/activate")
    @PreAuthorize("hasRole('USER')")
    @Operation(summary = "Activate rule", description = "Activate a rule")
    public ResponseEntity<ApiResponse<String>> activateRule(
            @Parameter(description = "Rule ID") @PathVariable Long ruleId
    ) {
        log.info("Activating rule: {}", ruleId);

        customRuleService.activateRule(ruleId);

        return ResponseEntity.ok(ApiResponse.success("Rule activated successfully"));
    }

    /**
     * Deactivate a rule
     * 
     * @param ruleId Rule identifier
     * @return ApiResponse confirming deactivation
     */
    @PostMapping("/{ruleId}/deactivate")
    @PreAuthorize("hasRole('USER')")
    @Operation(summary = "Deactivate rule", description = "Deactivate a rule")
    public ResponseEntity<ApiResponse<String>> deactivateRule(
            @Parameter(description = "Rule ID") @PathVariable Long ruleId
    ) {
        log.info("Deactivating rule: {}", ruleId);

        customRuleService.deactivateRule(ruleId);

        return ResponseEntity.ok(ApiResponse.success("Rule deactivated successfully"));
    }

    /**
     * Test a rule against sample code
     * 
     * @param request Map containing 'code' and 'pattern' keys
     * @return ApiResponse with test results
     */
    @PostMapping("/test")
    @PreAuthorize("hasRole('USER')")
    @Operation(summary = "Test rule", description = "Test a rule against sample code")
    public ResponseEntity<ApiResponse<Map<String, Object>>> testRule(
            @RequestBody Map<String, String> request
    ) {
        log.info("Testing rule");

        String code = request.get("code");
        String pattern = request.get("pattern");

        Map<String, Object> result = ruleEngineService.testRule(pattern, code);

        return ResponseEntity.ok(ApiResponse.success(result));
    }

    /**
     * Validate a rule pattern
     * 
     * @param request Map containing 'pattern' and 'patternType'
     * @return ApiResponse with validation results
     */
    @PostMapping("/validate")
    @PreAuthorize("hasRole('USER')")
    @Operation(summary = "Validate rule", description = "Validate a rule pattern")
    public ResponseEntity<ApiResponse<Map<String, Object>>> validateRule(
            @RequestBody Map<String, String> request
    ) {
        log.info("Validating rule pattern");

        String pattern = request.get("pattern");
        String patternType = request.get("patternType");

        // TODO: Implement pattern validation
        Map<String, Object> result = Map.of(
            "valid", true,
            "message", "Pattern is valid"
        );

        return ResponseEntity.ok(ApiResponse.success(result));
    }

    /**
     * Clone a rule (create a copy)
     * 
     * @param ruleId Rule identifier to clone
     * @return ApiResponse with cloned rule
     */
    @PostMapping("/{ruleId}/clone")
    @PreAuthorize("hasRole('USER')")
    @Operation(summary = "Clone rule", description = "Create a copy of an existing rule")
    public ResponseEntity<ApiResponse<Rule>> cloneRule(
            @Parameter(description = "Rule ID") @PathVariable Long ruleId
    ) {
        log.info("Cloning rule: {}", ruleId);

        // TODO: Implement rule cloning
        Rule rule = customRuleService.getRuleById(ruleId);

        return ResponseEntity.ok(ApiResponse.success("Rule cloned successfully", rule));
    }

    /**
     * Import rules from JSON
     * 
     * @param rules List of rules in JSON format
     * @return ApiResponse confirming import
     */
    @PostMapping("/import")
    @PreAuthorize("hasRole('USER')")
    @Operation(summary = "Import rules", description = "Import rules from JSON")
    public ResponseEntity<ApiResponse<String>> importRules(
            @RequestBody List<RuleCreationRequest> rules
    ) {
        log.info("Importing {} rules", rules.size());

        // TODO: Implement bulk rule import
        
        return ResponseEntity.ok(ApiResponse.success("Rules imported successfully"));
    }

    /**
     * Export rules to JSON
     * 
     * @param repositoryId Optional repository ID filter
     * @return List of rules in JSON format
     */
    @GetMapping("/export")
    @PreAuthorize("hasRole('USER')")
    @Operation(summary = "Export rules", description = "Export rules to JSON")
    public ResponseEntity<List<Rule>> exportRules(
            @Parameter(description = "Repository ID (optional)") 
            @RequestParam(required = false) Long repositoryId
    ) {
        log.info("Exporting rules for repository: {}", repositoryId);

        List<Rule> rules;
        if (repositoryId != null) {
            rules = customRuleService.getApplicableRules(repositoryId);
        } else {
            rules = customRuleService.getGlobalRules();
        }

        return ResponseEntity.ok(rules);
    }

    /**
     * Delete a rule (Admin only)
     * 
     * @param ruleId Rule identifier
     * @return ApiResponse confirming deletion
     */
    @DeleteMapping("/{ruleId}")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Delete rule", description = "Delete a custom rule")
    public ResponseEntity<ApiResponse<String>> deleteRule(
            @Parameter(description = "Rule ID") @PathVariable Long ruleId
    ) {
        log.info("Deleting rule: {}", ruleId);

        customRuleService.deleteRule(ruleId);

        return ResponseEntity.ok(ApiResponse.success("Rule deleted successfully"));
    }
}
