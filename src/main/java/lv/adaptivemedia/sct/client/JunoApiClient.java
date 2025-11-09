package lv.adaptivemedia.sct.client;

import lv.adaptivemedia.sct.config.JunoApiConfig;
import lv.adaptivemedia.sct.dto.JunoActionResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.ExchangeStrategies;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;

import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Service
@Slf4j
public class JunoApiClient {

    private final WebClient webClient;
    private final JunoApiConfig config;

    public JunoApiClient(JunoApiConfig config) {
        this.config = config;
        final int size = 10 * 1024 * 1024;

        final ExchangeStrategies strategies = ExchangeStrategies.builder()
                .codecs(codecs -> codecs.defaultCodecs().maxInMemorySize(size))
                .build();

        this.webClient = WebClient.builder()
                .baseUrl(config.getBaseUrl())
                .exchangeStrategies(strategies)
                .build();
    }

    public List<JunoActionResponse> fetchHistoricalData() {
        log.info("Fetching historical data from Juno API");

        // Juno generates data for past 10 days
        LocalDate toDate = LocalDate.now();
        LocalDate fromDate = toDate.minusDays(10);

        try {
            List<JunoActionResponse> actions = webClient.get()
                    .uri(uriBuilder -> uriBuilder
                            .path("/sales-data")
                            .queryParam("fromDate", fromDate.toString())
                            .queryParam("toDate", toDate.toString())
                            .build())
                    .retrieve()
                    .bodyToMono(new ParameterizedTypeReference<List<JunoActionResponse>>() {})
                    .timeout(Duration.ofMillis(config.getReadTimeout()))
                    .block();

            log.info("Successfully fetched {} historical actions", actions != null ? actions.size() : 0);
            return actions != null ? actions : List.of();
        } catch (Exception e) {
            log.error("Error fetching historical data: {}", e.getMessage(), e);
            return List.of();
        }
    }

    public List<JunoActionResponse> fetchRecentActions(LocalDateTime since) {
        log.info("Fetching recent actions since: {}", since);

        // Fetch from the last sync date to now
        LocalDate fromDate = since.toLocalDate();
        LocalDate toDate = LocalDate.now();

        try {
            List<JunoActionResponse> actions = webClient.get()
                    .uri(uriBuilder -> uriBuilder
                            .path("/sales-data")
                            .queryParam("fromDate", fromDate.toString())
                            .queryParam("toDate", toDate.toString())
                            .build())
                    .retrieve()
                    .bodyToMono(new ParameterizedTypeReference<List<JunoActionResponse>>() {})
                    .timeout(Duration.ofMillis(config.getReadTimeout()))
                    .onErrorResume(e -> {
                        log.warn("Error fetching recent actions, returning empty list: {}",
                                e.getMessage());
                        return Mono.just(List.of());
                    })
                    .block();

            log.info("Successfully fetched {} recent actions",
                    actions != null ? actions.size() : 0);
            return actions != null ? actions : List.of();
        } catch (Exception e) {
            log.error("Error fetching recent actions: {}", e.getMessage());
            return List.of();
        }
    }
}