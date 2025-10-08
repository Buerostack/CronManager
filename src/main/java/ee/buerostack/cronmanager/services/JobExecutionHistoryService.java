package ee.buerostack.cronmanager.services;

import ee.buerostack.cronmanager.model.JobExecutionHistory;
import ee.buerostack.cronmanager.repository.JobExecutionHistoryRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;

@Slf4j
@Service
@RequiredArgsConstructor
public class JobExecutionHistoryService {

    private final JobExecutionHistoryRepository repository;

    @Transactional
    public void recordExecution(JobExecutionHistory history) {
        try {
            repository.save(history);
            log.debug("Recorded execution for job: {} with status: {}",
                    history.getJobName(), history.getStatus());
        } catch (Exception e) {
            log.error("Failed to record job execution history for job: {}",
                    history.getJobName(), e);
        }
    }

    @Transactional
    public JobExecutionHistory recordAttempt(
            String jobName,
            String jobGroup,
            String jobType,
            int attemptNumber,
            int maxAttempts,
            JobExecutionHistory.ExecutionStatus status,
            String httpMethod,
            String httpUrl,
            Integer httpStatusCode,
            String responseBody,
            String errorMessage,
            Long durationMs) {

        JobExecutionHistory history = JobExecutionHistory.builder()
                .jobName(jobName)
                .jobGroup(jobGroup)
                .jobType(jobType)
                .executionTime(Instant.now())
                .durationMs(durationMs)
                .status(status)
                .httpMethod(httpMethod)
                .httpUrl(httpUrl)
                .httpStatusCode(httpStatusCode)
                .attemptNumber(attemptNumber)
                .maxAttempts(maxAttempts)
                .responseBody(responseBody)
                .errorMessage(errorMessage)
                .build();

        recordExecution(history);
        return history;
    }
}
