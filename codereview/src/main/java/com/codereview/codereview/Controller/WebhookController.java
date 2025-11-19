package com.codereview.codereview.Controller;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.codereview.codereview.Model.dto.response.ApiResponse;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;


@Slf4j
@RestController
@RequestMapping("/webhooks")
@RequiredArgsConstructor
public class WebhookController {

    private final GitHubWebhookService gitHubWebhookService;
    private final GitLabWebhookService gitLabWebhookService;
    private final WebhookSignatureValidator signatureValidator;

    @PostMapping("/github")
    public ResponseEntity<ApiResponse<String>> handleGitHubWebhook(
            @RequestBody String payload,
            @RequestHeader(value = "X-GitHub-Event", required = false) String event,
            @RequestHeader(value = "X-Hub-Signature-256", required = false) String signature,
            @RequestHeader(value = "X-GitHub-Delivery", required = false) String deliveryId
    ) {
        log.info("Received GitHub webhook - Event: {}, Delivery: {}", event, deliveryId);

        try {
            if (!signatureValidator.validateGitHubSignature(payload, signature)) {
                log.warn("Invalid GitHub webhook signature");
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                        .body(ApiResponse.error("Invalid webhook signature"));
            }

            gitHubWebhookService.processWebhook(payload, event);
            return ResponseEntity.ok(ApiResponse.success("Webhook processed successfully", deliveryId));

        } catch (Exception e) {
            log.error("Error processing GitHub webhook", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(ApiResponse.error("Error processing webhook: " + e.getMessage()));
        }
    }

    @PostMapping("/gitlab")
    public ResponseEntity<ApiResponse<String>> handleGitLabWebhook(
            @RequestBody String payload,
            @RequestHeader(value = "X-Gitlab-Event", required = false) String event,
            @RequestHeader(value = "X-Gitlab-Token", required = false) String token,
            @RequestHeader(value = "X-Gitlab-Event-UUID", required = false) String eventUuid
    ) {
        log.info("Received GitLab webhook - Event: {}, UUID: {}", event, eventUuid);

        try {
            if (!signatureValidator.validateGitLabSignature(token)) {
                log.warn("Invalid GitLab webhook token");
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                        .body(ApiResponse.error("Invalid webhook token"));
            }

            gitLabWebhookService.processWebhook(payload, event);
            return ResponseEntity.ok(ApiResponse.success("Webhook processed successfully", eventUuid));

        } catch (Exception e) {
            log.error("Error processing GitLab webhook", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(ApiResponse.error("Error processing webhook: " + e.getMessage()));
        }
    }

    @GetMapping("/health")
    public ResponseEntity<ApiResponse<String>> healthCheck() {
        return ResponseEntity.ok(ApiResponse.success("Webhook service is healthy"));
    }
}
