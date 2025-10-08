package ee.buerostack.cronmanager.model;

import ee.buerostack.cronmanager.services.HttpHelper;
import ee.buerostack.cronmanager.services.JobExecutionHistoryService;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.Setter;
import lombok.extern.slf4j.Slf4j;
import org.quartz.Job;
import org.quartz.JobDataMap;
import org.quartz.JobExecutionContext;
import org.quartz.JobExecutionException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

@Slf4j
@Getter
@Setter
@Component
@RequiredArgsConstructor
public class HttpRequestJob extends YamlJob implements Job {
    private String method;
    private String url;

    @Autowired(required = false)
    private JobExecutionHistoryService historyService;

    public String getType() {
        return "http";
    }

    @Override
    public void execute(JobExecutionContext context) throws JobExecutionException {
        super.execute(context);

        String parentResult = (String) context.getResult();

        if (!parentResult.isEmpty()) {
            throw new JobExecutionException("Stopped execution: current time outside defined limits: %d [ %d -> %d ]".formatted(System.currentTimeMillis(), getStartDate(),  getEndDate()));
        }

        method = context.getJobDetail().getJobDataMap().getString("method");
        url = context.getJobDetail().getJobDataMap().getString("url");

        try {
            var response = HttpHelper.doRequestWithRetry(
                    method,
                    url,
                    getRetryCount(),
                    getRetryDelay(),
                    getIgnoreFailures(),
                    historyService,
                    getName(),
                    context.getJobDetail().getKey().getGroup()
            );

            if (response != null && response.getBody() != null) {
                log.info(response.getBody());
            }
        } catch (Exception e) {
            log.error("Job {} failed: {}", getName(), e.getMessage());
            if (!getIgnoreFailures()) {
                throw new JobExecutionException("HTTP request failed", e);
            }
        }
    }

    @Override
    public String toString() {
        return String.format("%s (%s) => %s: %s [%d -> %d]",
                getName(),
                getTrigger(),
                getMethod(),
                getUrl(),
                getStartDate(),
                getEndDate());
    }

    @Override
    public JobDataMap getJobData() {
        JobDataMap map = super.getJobData();
        map.put("method", method);
        map.put("url", url);
        return map;
    }
}
