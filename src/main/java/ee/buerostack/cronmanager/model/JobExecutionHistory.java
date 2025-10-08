package ee.buerostack.cronmanager.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;

@Entity
@Table(name = "job_execution_history", indexes = {
        @Index(name = "idx_job_name", columnList = "job_name"),
        @Index(name = "idx_execution_time", columnList = "execution_time"),
        @Index(name = "idx_status", columnList = "status")
})
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class JobExecutionHistory {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "job_name", nullable = false, length = 255)
    private String jobName;

    @Column(name = "job_group", length = 255)
    private String jobGroup;

    @Column(name = "job_type", length = 50)
    private String jobType;

    // Execution details
    @Column(name = "execution_time", nullable = false)
    private Instant executionTime;

    @Column(name = "duration_ms")
    private Long durationMs;

    @Column(name = "status", length = 50)
    @Enumerated(EnumType.STRING)
    private ExecutionStatus status;

    // HTTP-specific fields
    @Column(name = "http_method", length = 10)
    private String httpMethod;

    @Column(name = "http_url", columnDefinition = "TEXT")
    private String httpUrl;

    @Column(name = "http_status_code")
    private Integer httpStatusCode;

    // Retry tracking
    @Column(name = "attempt_number")
    private Integer attemptNumber;

    @Column(name = "max_attempts")
    private Integer maxAttempts;

    @Column(name = "retry_reason", columnDefinition = "TEXT")
    private String retryReason;

    // Result/error details
    @Column(name = "response_body", columnDefinition = "TEXT")
    private String responseBody;

    @Column(name = "error_message", columnDefinition = "TEXT")
    private String errorMessage;

    @Column(name = "stack_trace", columnDefinition = "TEXT")
    private String stackTrace;

    public enum ExecutionStatus {
        SUCCESS,
        FAILED,
        RETRYING,
        SKIPPED
    }
}
