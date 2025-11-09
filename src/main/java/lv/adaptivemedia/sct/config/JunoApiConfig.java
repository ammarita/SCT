package lv.adaptivemedia.sct.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

@Configuration
@ConfigurationProperties(prefix = "juno.api")
@Data
public class JunoApiConfig {
    private String baseUrl;
    private long pollingInterval;
    private int connectionTimeout;
    private int readTimeout;
}
