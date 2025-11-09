package lv.adaptivemedia.sct.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

@Component
@ConfigurationProperties(prefix = "landing-pages")
@Data
public class LandingPagesConfig {
    private List<LandingPageEntry> landingPages = new ArrayList<>();

    @Data
    public static class LandingPageEntry {
        private String code;
        private String name;
        private List<String> trackingIds = new ArrayList<>();
    }

}