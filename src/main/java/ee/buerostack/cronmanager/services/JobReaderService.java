package ee.buerostack.cronmanager.services;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import ee.buerostack.cronmanager.model.HttpRequestJob;
import ee.buerostack.cronmanager.model.ShellExecuteJob;
import ee.buerostack.cronmanager.model.YamlJob;

import ee.buerostack.cronmanager.utils.LoggingUtils;
import lombok.extern.slf4j.Slf4j;
import org.quartz.SchedulerException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Slf4j
@Service
public class JobReaderService {

    final ObjectMapper mapper;
    final CronService cron;

    String configPath;

    @Autowired
    public JobReaderService(@Qualifier("ymlMapper") ObjectMapper mapper,
                            CronService cron,
                            @Value("${application.configPath}") String configPath) {
        this.mapper = mapper;
        this.cron = cron;
        this.configPath = configPath;

        readServices();
    }

    public void readServices() {
        readServices(configPath);
    }

    public void readServices(String path) {
        try {
            Files.walk(Paths.get(path))
                    .filter(f -> !f.toFile().isDirectory())
                    .filter(f -> f.toString().endsWith(".yaml") || f.toString().endsWith(".yml"))
                    .forEach(file -> readServicesFromFile(file));
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    private String pathToGroupName(Path configRoot, Path filePath) {
        // Generate group name from directory structure
        // Example: DSL/samples/http/monitoring.yaml -> http-monitoring
        Path relativePath = configRoot.relativize(filePath);
        String pathString = relativePath.toString();

        // Remove file extension and replace path separators with dashes
        String groupName = pathString.substring(0, pathString.lastIndexOf('.'))
                .replace(File.separator, "-")
                .replace("/", "-");

        return groupName;
    }

    public void readServicesFromFile(Path filePath) {
        File file = filePath.toFile();
        log.info("Loading jobs from " + file.getAbsolutePath());
        String groupName = pathToGroupName(Paths.get(configPath), filePath);
        List<YamlJob> jobs = readService(groupName, file);
        log.info("Group " + groupName + ", jobs:" + LoggingUtils.listToString(jobs));
        try {
            for (YamlJob job : jobs) {
                cron.scheduleJob(groupName, job);
            }
        } catch (SchedulerException schx) {
            throw new RuntimeException(schx);
        }
    }

    public List<YamlJob> readService(String groupName, File serviceFile) {
        try {
            Map<String, JsonNode> map = mapper.readValue(serviceFile, new TypeReference<>() {
            });
            return map.entrySet().stream().map(
                    this::nodeToJob).collect(Collectors.toList());
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    private YamlJob nodeToJob(Map.Entry<String, JsonNode> entry) {
        try {
            String type = entry.getValue().get("type").textValue();

            if ("http".equals(type)) {
                HttpRequestJob job =  mapper.treeToValue(entry.getValue(), HttpRequestJob.class);;
                job.setName(entry.getKey());
                return job;
            } else if ("exec".equals(type)) {
                ShellExecuteJob job =  mapper.treeToValue(entry.getValue(), ShellExecuteJob.class);;
                job.setName(entry.getKey());
                return job;
            }
            throw new RuntimeException("Could not parse job type: "+type);
        } catch (JsonProcessingException ex) {
            throw new RuntimeException(ex);
        }
    }

}
