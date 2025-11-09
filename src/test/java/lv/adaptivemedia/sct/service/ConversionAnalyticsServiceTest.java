package lv.adaptivemedia.sct.service;

import lv.adaptivemedia.sct.dto.CommissionResponse;
import lv.adaptivemedia.sct.dto.ConversionRateResponse;
import lv.adaptivemedia.sct.dto.ProductConversionResponse;
import lv.adaptivemedia.sct.repository.ActionRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ConversionAnalyticsServiceTest {

    @Mock
    private ActionRepository actionRepository;

    @InjectMocks
    private ConversionAnalyticsService service;

    private LocalDateTime startDate;
    private LocalDateTime endDate;

    @BeforeEach
    void setUp() {
        startDate = LocalDateTime.of(2025, 1, 1, 0, 0);
        endDate = LocalDateTime.of(2025, 12, 31, 23, 59);
    }

    @Test
    void getConversionRate_ShouldCalculateCorrectly() {
        String landingCode = "ABB";
        when(actionRepository.countByLandingPageAndTypeAndDateRange(
                eq(landingCode), eq("VISIT"), any(), any()))
                .thenReturn(1000L);
        when(actionRepository.countByLandingPageAndTypeAndDateRange(
                eq(landingCode), eq("PURCHASE"), any(), any()))
                .thenReturn(150L);

        ConversionRateResponse response = service.getConversionRate(
                landingCode, startDate, endDate);

        assertThat(response.getLandingPageCode()).isEqualTo("ABB");
        assertThat(response.getVisitCount()).isEqualTo(1000);
        assertThat(response.getPurchaseCount()).isEqualTo(150);
        assertThat(response.getConversionRate()).isEqualTo(0.15);
    }

    @Test
    void getConversionRate_WithZeroVisits_ShouldReturnZero() {
        String landingCode = "TBS";
        when(actionRepository.countByLandingPageAndTypeAndDateRange(
                anyString(), anyString(), any(), any()))
                .thenReturn(0L);

        ConversionRateResponse response = service.getConversionRate(
                landingCode, startDate, endDate);

        assertThat(response.getConversionRate()).isEqualTo(0.0);
    }

    @Test
    void getTotalCommission_ShouldReturnCorrectSum() {
        String landingCode = "EKW";
        BigDecimal expectedCommission = new BigDecimal("12345.67");
        when(actionRepository.sumCommissionByLandingPageAndDateRange(
                eq(landingCode), any(), any()))
                .thenReturn(expectedCommission);

        CommissionResponse response = service.getTotalCommission(
                landingCode, startDate, endDate);

        assertThat(response.getLandingPageCode()).isEqualTo("EKW");
        assertThat(response.getTotalCommission()).isEqualByComparingTo("12345.67");
    }

    @Test
    void getProductConversions_ShouldCalculateAllProducts() {
        List<String> productIds = List.of("PROD-001", "PROD-002");
        when(actionRepository.findDistinctProductIdsByDateRange(any(), any()))
                .thenReturn(productIds);

        when(actionRepository.countByProductAndTypeAndDateRange(
                eq("PROD-001"), eq("VISIT"), any(), any()))
                .thenReturn(500L);
        when(actionRepository.countByProductAndTypeAndDateRange(
                eq("PROD-001"), eq("PURCHASE"), any(), any()))
                .thenReturn(100L);

        when(actionRepository.countByProductAndTypeAndDateRange(
                eq("PROD-002"), eq("VISIT"), any(), any()))
                .thenReturn(300L);
        when(actionRepository.countByProductAndTypeAndDateRange(
                eq("PROD-002"), eq("PURCHASE"), any(), any()))
                .thenReturn(30L);

        ProductConversionResponse response = service.getProductConversions(
                startDate, endDate);

        assertThat(response.getProducts()).hasSize(2);

        ProductConversionResponse.ProductConversion prod1 = response.getProducts().get(0);
        assertThat(prod1.getProductId()).isEqualTo("PROD-001");
        assertThat(prod1.getVisitCount()).isEqualTo(500);
        assertThat(prod1.getPurchaseCount()).isEqualTo(100);
        assertThat(prod1.getConversionRate()).isEqualTo(0.2);

        ProductConversionResponse.ProductConversion prod2 = response.getProducts().get(1);
        assertThat(prod2.getProductId()).isEqualTo("PROD-002");
        assertThat(prod2.getConversionRate()).isEqualTo(0.1);
    }
}