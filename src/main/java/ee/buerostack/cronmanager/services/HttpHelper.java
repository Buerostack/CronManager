package ee.buerostack.cronmanager.services;

import ee.buerostack.cronmanager.model.JobExecutionHistory;
import lombok.NoArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpMethod;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

@Slf4j
@Service
@NoArgsConstructor
public class HttpHelper {

    public static ResponseEntity<String> doRequest(String method, String url) {
        return doRequestWithRetry(method, url, 0, 1000, false, null, null, null);
    }

    public static ResponseEntity<String> doRequestWithRetry(
            String method,
            String url,
            int retryCount,
            int retryDelay,
            boolean ignoreFailures,
            JobExecutionHistoryService historyService,
            String jobName,
            String jobGroup) {

        RestClient client = RestClient.create();
        Exception lastException = null;

        int attempts = retryCount + 1; // Initial attempt + retries

        for (int attempt = 1; attempt <= attempts; attempt++) {
            long startTime = System.currentTimeMillis();

            try {
                log.debug("Attempt {}/{} for {} {}", attempt, attempts, method, url);

                ResponseEntity<String> response = client.method(HttpMethod.valueOf(method))
                        .uri(url)
                        .retrieve()
                        .toEntity(String.class);

                long duration = System.currentTimeMillis() - startTime;

                if (attempt > 1) {
                    log.info("Request succeeded on attempt {}/{}", attempt, attempts);
                }

                // Record successful attempt
                if (historyService != null) {
                    historyService.recordAttempt(
                            jobName,
                            jobGroup,
                            "http",
                            attempt,
                            attempts,
                            JobExecutionHistory.ExecutionStatus.SUCCESS,
                            method,
                            url,
                            response.getStatusCode().value(),
                            truncateBody(response.getBody()),
                            null,
                            duration
                    );
                }

                return response;

            } catch (Exception e) {
                lastException = e;
                long duration = System.currentTimeMillis() - startTime;

                // Record failed/retrying attempt
                if (historyService != null) {
                    JobExecutionHistory.ExecutionStatus status =
                            (attempt < attempts) ? JobExecutionHistory.ExecutionStatus.RETRYING
                                                 : JobExecutionHistory.ExecutionStatus.FAILED;

                    historyService.recordAttempt(
                            jobName,
                            jobGroup,
                            "http",
                            attempt,
                            attempts,
                            status,
                            method,
                            url,
                            null,
                            null,
                            e.getMessage(),
                            duration
                    );
                }

                if (attempt < attempts) {
                    log.warn("Attempt {}/{} failed for {} {}: {}. Retrying in {}ms...",
                            attempt, attempts, method, url, e.getMessage(), retryDelay);

                    try {
                        Thread.sleep(retryDelay);
                    } catch (InterruptedException ie) {
                        Thread.currentThread().interrupt();
                        log.error("Retry interrupted", ie);
                        break;
                    }
                } else {
                    log.error("All {} attempts failed for {} {}: {}",
                            attempts, method, url, e.getMessage());
                }
            }
        }

        // If we get here, all attempts failed
        if (ignoreFailures) {
            log.warn("Ignoring failure after {} attempts for {} {}", attempts, method, url);
            return null;
        } else {
            throw new RuntimeException("Request failed after " + attempts + " attempts", lastException);
        }
    }

    private static String truncateBody(String body) {
        if (body == null) return null;
        return body.length() > 1000 ? body.substring(0, 1000) + "..." : body;
    }
}
