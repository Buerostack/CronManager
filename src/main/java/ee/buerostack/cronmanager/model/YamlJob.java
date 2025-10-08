package ee.buerostack.cronmanager.model;

import lombok.Data;
import org.quartz.Job;
import org.quartz.JobDataMap;
import org.quartz.JobExecutionContext;
import org.quartz.JobExecutionException;

import java.util.Date;

@Data
public abstract class YamlJob implements Job {

    private String name;
    private String trigger;

    private Long startDate;
    private Long endDate;

    // Retry configuration
    private Integer retryCount = 0;
    private Integer retryDelay = 1000; // milliseconds
    private Boolean ignoreFailures = false;

    public YamlJob() {
    }

    public abstract String getType();

    public String getTriggerName() {
        return getName() + "_trigger";
    }

    public void execute(JobExecutionContext context) throws JobExecutionException {
        name = context.getJobDetail().getJobDataMap().getString("name");
        trigger = context.getJobDetail().getJobDataMap().getString("trigger");
        startDate = context.getJobDetail().getJobDataMap().containsKey("startDate") ?
                context.getJobDetail().getJobDataMap().getLong("startDate") :
                null;
        endDate = context.getJobDetail().getJobDataMap().containsKey("endDate") ?
                context.getJobDetail().getJobDataMap().getLong("endDate") :
                null;
        retryCount = context.getJobDetail().getJobDataMap().containsKey("retryCount") ?
                context.getJobDetail().getJobDataMap().getInt("retryCount") :
                0;
        retryDelay = context.getJobDetail().getJobDataMap().containsKey("retryDelay") ?
                context.getJobDetail().getJobDataMap().getInt("retryDelay") :
                1000;
        ignoreFailures = context.getJobDetail().getJobDataMap().containsKey("ignoreFailures") ?
                context.getJobDetail().getJobDataMap().getBoolean("ignoreFailures") :
                false;

        if (startDate != null && System.currentTimeMillis() < startDate) {
            context.setResult("<");
        }  else if (endDate != null && System.currentTimeMillis() > endDate){
            context.setResult(">");
        } else{
            context.setResult("");
        }
    }

    public JobDataMap getJobData() {
        JobDataMap map = new JobDataMap();
        map.put("name", name);
        map.put("trigger", trigger);
        if (startDate != null)
            map.put("startDate", startDate);
        if (endDate != null)
            map.put("endDate", endDate);
        if (retryCount != null && retryCount > 0)
            map.put("retryCount", retryCount);
        if (retryDelay != null)
            map.put("retryDelay", retryDelay);
        if (ignoreFailures != null)
            map.put("ignoreFailures", ignoreFailures);
        return map;
    }

}
