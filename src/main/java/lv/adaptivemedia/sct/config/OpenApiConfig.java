package lv.adaptivemedia.sct.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI salesConversionTrackerOpenAPI() {

        Info info = new Info()
                .title("Sales Conversion Tracker API")
                .version("1.0.0")
                .description("API for tracking and analyzing sales conversion data from affiliate landing pages. " +
                        "This application polls data from Juno API and provides analytics endpoints for conversion rates, " +
                        "commission calculations, and product performance metrics.");

        return new OpenAPI()
                .info(info);
    }
}
