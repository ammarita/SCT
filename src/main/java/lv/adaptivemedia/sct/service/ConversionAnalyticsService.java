package lv.adaptivemedia.sct.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import lv.adaptivemedia.sct.dto.CommissionResponse;
import lv.adaptivemedia.sct.dto.ConversionRateResponse;
import lv.adaptivemedia.sct.dto.ProductConversionResponse;
import lv.adaptivemedia.sct.repository.ActionRepository;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
@Slf4j
@RequiredArgsConstructor
public class ConversionAnalyticsService {
    private final ActionRepository actionRepository;

    public ConversionRateResponse getConversionRate(
            String landingPageCode,
            LocalDateTime startDate,
            LocalDateTime endDate) {

        log.info("Calculating conversion rate for landing page: {} between {} and {}",
                landingPageCode, startDate, endDate);

        long visitCount = actionRepository.countByLandingPageAndTypeAndDateRange(
                landingPageCode, "VISIT", startDate, endDate);

        long purchaseCount = actionRepository.countByLandingPageAndTypeAndDateRange(
                landingPageCode, "PURCHASE", startDate, endDate);

        double conversionRate = visitCount > 0
                ? (double) purchaseCount / visitCount
                : 0.0;

        ConversionRateResponse response = new ConversionRateResponse();
        response.setLandingPageCode(landingPageCode);
        response.setStartDate(startDate);
        response.setEndDate(endDate);
        response.setVisitCount(visitCount);
        response.setPurchaseCount(purchaseCount);
        response.setConversionRate(
                BigDecimal.valueOf(conversionRate)
                        .setScale(4, RoundingMode.HALF_UP)
                        .doubleValue()
        );

        log.info("Conversion rate calculated: {}% ({}/{})",
                response.getConversionRate() * 100, purchaseCount, visitCount);

        return response;
    }

    public CommissionResponse getTotalCommission(
            String landingPageCode,
            LocalDateTime startDate,
            LocalDateTime endDate) {

        log.info("Calculating total commission for landing page: {} between {} and {}",
                landingPageCode, startDate, endDate);

        BigDecimal totalCommission = actionRepository
                .sumCommissionByLandingPageAndDateRange(
                        landingPageCode, startDate, endDate);

        CommissionResponse response = new CommissionResponse();
        response.setLandingPageCode(landingPageCode);
        response.setStartDate(startDate);
        response.setEndDate(endDate);
        response.setTotalCommission(
                totalCommission.setScale(2, RoundingMode.HALF_UP));

        log.info("Total commission calculated: {}", response.getTotalCommission());

        return response;
    }

    public ProductConversionResponse getProductConversions(
            LocalDateTime startDate,
            LocalDateTime endDate) {

        log.info("Calculating product conversions between {} and {}",
                startDate, endDate);

        List<String> productIds = actionRepository
                .findDistinctProductIdsByDateRange(startDate, endDate);

        List<ProductConversionResponse.ProductConversion> products = productIds.stream()
                .map(productId -> calculateProductConversion(
                        productId, startDate, endDate))
                .collect(Collectors.toList());

        ProductConversionResponse response = new ProductConversionResponse();
        response.setStartDate(startDate);
        response.setEndDate(endDate);
        response.setProducts(products);

        log.info("Product conversions calculated for {} products", products.size());

        return response;
    }

    private ProductConversionResponse.ProductConversion calculateProductConversion(
            String productId,
            LocalDateTime startDate,
            LocalDateTime endDate) {

        long visitCount = actionRepository.countByProductAndTypeAndDateRange(
                productId, "VISIT", startDate, endDate);

        long purchaseCount = actionRepository.countByProductAndTypeAndDateRange(
                productId, "PURCHASE", startDate, endDate);

        double conversionRate = visitCount > 0
                ? (double) purchaseCount / visitCount
                : 0.0;

        ProductConversionResponse.ProductConversion conversion =
                new ProductConversionResponse.ProductConversion();
        conversion.setProductId(productId);
        conversion.setVisitCount(visitCount);
        conversion.setPurchaseCount(purchaseCount);
        conversion.setConversionRate(
                BigDecimal.valueOf(conversionRate)
                        .setScale(4, RoundingMode.HALF_UP)
                        .doubleValue()
        );

        return conversion;
    }
}
