package ee.buerostack.cronmanager.configuration;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Configuration;

import java.util.HashMap;
import java.util.Map;

@Data
@Configuration
@ConfigurationProperties(prefix = "application")
@EnableConfigurationProperties
public class ApplicationProperties {
    private String configPath;
    private String allowedOrigins;
    private Map<String, String> shellEnvironment = new HashMap<>();
    private String appRootPath = "/app";
}
