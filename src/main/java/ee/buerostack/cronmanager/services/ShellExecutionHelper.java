package ee.buerostack.cronmanager.services;

import ee.buerostack.cronmanager.configuration.ApplicationProperties;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.io.BufferedReader;
import java.io.File;
import java.io.IOException;
import java.io.InputStreamReader;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@Slf4j
@Service
public class ShellExecutionHelper {

    public static final String DEFAULT_ROOTPATH = "/app";

    private final String[] environment;
    private static String appRootPath;

    @Autowired
    public ShellExecutionHelper(ApplicationProperties properties) {
        // Convert Map to String[] in KEY=VALUE format
        List<String> envList = new ArrayList<>();
        Map<String, String> environmentMap = properties.getShellEnvironment();
        if (environmentMap != null) {
            environmentMap.forEach((key, value) -> envList.add(key + "=" + value));
        }
        this.environment = envList.toArray(new String[0]);

        appRootPath = properties.getAppRootPath();
        if (appRootPath == null || appRootPath.isEmpty()) {
            appRootPath = DEFAULT_ROOTPATH;
        }

        log.info("ShellExecutionHelper initialized with {} environment variables", envList.size());
    }

    public List<String> execute(String command) throws IOException {
        File dir = new File(appRootPath);

        Process process = Runtime.getRuntime().exec(command, environment, dir);
        BufferedReader reader = new BufferedReader(new InputStreamReader(process.getInputStream()));
        return reader.lines().toList();
    }

    public static List<String> executeWithoutEnvironment(String command) throws IOException {
        File dir = new File(appRootPath);
        Process process = Runtime.getRuntime().exec(command, null, dir);
        BufferedReader reader = new BufferedReader(new InputStreamReader(process.getInputStream()));
        return reader.lines().toList();
    }

}
