package lv.adaptivemedia.sct.service;

import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import lv.adaptivemedia.sct.client.JunoApiClient;
import lv.adaptivemedia.sct.config.LandingPagesConfig;
import lv.adaptivemedia.sct.domain.Action;
import lv.adaptivemedia.sct.dto.JunoActionResponse;
import lv.adaptivemedia.sct.repository.ActionRepository;
import org.springframework.scheduling.annotation.Async;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

@Service
@Slf4j
@RequiredArgsConstructor
public class DataSyncService {

    private final JunoApiClient junoClient;
    private final ActionRepository actionRepository;
    private final LandingPagesConfig landingPagesConfig;

    private Set<String> relevantTrackingIds;
    private Map<String, String> trackingIdToLandingCode;
    private LocalDateTime lastSyncTime;
    private boolean historicalDataLoaded = false;

    @PostConstruct
    public void initialize() {
        log.info("Initializing DataSyncService");
        buildTrackingIdMappings();
        loadHistoricalData();
    }

    private void buildTrackingIdMappings() {
        relevantTrackingIds = new HashSet<>();
        trackingIdToLandingCode = new HashMap<>();

        for (LandingPagesConfig.LandingPageEntry page :
                landingPagesConfig.getLandingPages()) {
            for (String trackingId : page.getTrackingIds()) {
                relevantTrackingIds.add(trackingId);
                trackingIdToLandingCode.put(trackingId, page.getCode());
            }
        }

        log.info("Configured {} tracking IDs across {} landing pages",
                relevantTrackingIds.size(), landingPagesConfig.getLandingPages().size());
    }

    @Transactional
    public void loadHistoricalData() {
        if (historicalDataLoaded) {
            log.info("Historical data already loaded, skipping");
            return;
        }

        log.info("Starting historical data load");
        List<JunoActionResponse> historicalData = junoClient.fetchHistoricalData();

        int processed = processAndSaveActions(historicalData);
        historicalDataLoaded = true;
        lastSyncTime = LocalDateTime.now();

        log.info("Historical data load complete. Processed {} actions", processed);
    }

    @Scheduled(fixedDelayString = "${juno.api.polling-interval}")
    @Transactional
    public void pollForNewActions() {
        if (!historicalDataLoaded) {
            log.warn("Historical data not yet loaded, skipping poll");
            return;
        }

        log.info("Polling for new actions since {}", lastSyncTime);
        List<JunoActionResponse> recentActions =
                junoClient.fetchRecentActions(lastSyncTime);

        int processed = processAndSaveActions(recentActions);
        lastSyncTime = LocalDateTime.now();

        log.info("Poll complete. Processed {} new actions", processed);
    }

    private int processAndSaveActions(List<JunoActionResponse> actions) {
        if (actions == null || actions.isEmpty()) {
            return 0;
        }

        List<Action> relevantActions = actions.stream()
                .filter(this::isRelevantAction)
                .map(this::convertToEntity)
                .filter(action -> actionRepository.findByExternalActionId(
                        action.getExternalActionId()).isEmpty())
                .collect(Collectors.toList());

        if (!relevantActions.isEmpty()) {
            actionRepository.saveAll(relevantActions);
            log.info("Saved {} new actions to database", relevantActions.size());
        }

        return relevantActions.size();
    }

    private boolean isRelevantAction(JunoActionResponse response) {
        return relevantTrackingIds.contains(response.getTrackingId());
    }

    private Action convertToEntity(JunoActionResponse response) {
        String landingCode = trackingIdToLandingCode.get(response.getTrackingId());

        return Action.builder()
                .trackingId(response.getTrackingId())
                .landingPageCode(landingCode)
                .actionType(response.getType())
                .timestamp(response.getVisitDate())
                .productId(response.getProduct())
                .commissionAmount(response.getCommissionAmount())
                .externalActionId(response.getId().toString())
                .build();
    }
}