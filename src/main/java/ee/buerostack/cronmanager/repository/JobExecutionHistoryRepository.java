package ee.buerostack.cronmanager.repository;

import ee.buerostack.cronmanager.model.JobExecutionHistory;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.Instant;
import java.util.List;

@Repository
public interface JobExecutionHistoryRepository extends JpaRepository<JobExecutionHistory, Long> {

    // Find recent executions for a specific job
    List<JobExecutionHistory> findByJobNameOrderByExecutionTimeDesc(String jobName);

    // Find all executions in a time range
    List<JobExecutionHistory> findByExecutionTimeBetween(Instant start, Instant end);

    // Find failed executions
    List<JobExecutionHistory> findByStatus(JobExecutionHistory.ExecutionStatus status);

    // Find recent executions with limit
    @Query("SELECT jeh FROM JobExecutionHistory jeh ORDER BY jeh.executionTime DESC")
    List<JobExecutionHistory> findRecentExecutions(org.springframework.data.domain.Pageable pageable);

    // Count failures by job name in time range
    @Query("SELECT COUNT(jeh) FROM JobExecutionHistory jeh WHERE jeh.jobName = :jobName " +
           "AND jeh.status = 'FAILED' AND jeh.executionTime > :since")
    long countFailuresSince(@Param("jobName") String jobName, @Param("since") Instant since);
}
