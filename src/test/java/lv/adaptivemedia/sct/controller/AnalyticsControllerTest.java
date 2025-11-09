package lv.adaptivemedia.sct.controller;

import lv.adaptivemedia.sct.dto.CommissionResponse;
import lv.adaptivemedia.sct.dto.ConversionRateResponse;
import lv.adaptivemedia.sct.dto.ProductConversionResponse;
import lv.adaptivemedia.sct.service.ConversionAnalyticsService;
import lv.adaptivemedia.sct.utils.ValidationUtils;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.lenient;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@ExtendWith(MockitoExtension.class)
class AnalyticsControllerTest {

    @Mock
    private ConversionAnalyticsService analyticsService;

    @Mock
    private ValidationUtils validation;

    @InjectMocks
    private AnalyticsController analyticsController;

    private MockMvc mockMvc;

    private final LocalDate START_DATE = LocalDate.of(2023, 10, 1);
    private final LocalDate END_DATE = LocalDate.of(2023, 10, 31);
    private final DateTimeFormatter formatter = DateTimeFormatter.ISO_DATE;
    private final String LANDING_CODE = "TEST-LP";

    @BeforeEach
    void setup() {
        mockMvc = MockMvcBuilders.standaloneSetup(analyticsController).build();
        lenient().doNothing().when(validation).validateDateRange(any(), any());
        lenient().doNothing().when(validation).validateLandingPageCode(any());
    }

    @Test
    void getConversionRate_success() throws Exception {
        ConversionRateResponse mockResponse = new ConversionRateResponse();
        mockResponse.setLandingPageCode(LANDING_CODE);
        mockResponse.setStartDate(START_DATE.atStartOfDay());
        mockResponse.setEndDate(END_DATE.atTime(23, 59, 59));
        mockResponse.setVisitCount(100);
        mockResponse.setPurchaseCount(5);
        mockResponse.setConversionRate(0.05);

        when(analyticsService.getConversionRate(
                eq(LANDING_CODE), eq(START_DATE.atStartOfDay()), eq(END_DATE.atTime(23, 59, 59))))
                .thenReturn(mockResponse);

        mockMvc.perform(get("/api/analytics/conversion-rate")
                        .param("landingPageCode", LANDING_CODE)
                        .param("startDate", START_DATE.format(formatter))
                        .param("endDate", END_DATE.format(formatter))
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.landingPageCode").value(LANDING_CODE))
                .andExpect(jsonPath("$.conversionRate").value(0.05));
    }

    @Test
    void getTotalCommission_success() throws Exception {
        BigDecimal totalCommission = new BigDecimal("1234.56");
        CommissionResponse mockResponse = new CommissionResponse();
        mockResponse.setLandingPageCode(LANDING_CODE);
        mockResponse.setStartDate(START_DATE.atStartOfDay());
        mockResponse.setEndDate(END_DATE.atTime(23, 59, 59));
        mockResponse.setTotalCommission(totalCommission);

        when(analyticsService.getTotalCommission(
                eq(LANDING_CODE), eq(START_DATE.atStartOfDay()), eq(END_DATE.atTime(23, 59, 59))))
                .thenReturn(mockResponse);

        mockMvc.perform(get("/api/analytics/commission")
                        .param("landingPageCode", LANDING_CODE)
                        .param("startDate", START_DATE.format(formatter))
                        .param("endDate", END_DATE.format(formatter))
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.landingPageCode").value(LANDING_CODE))
                .andExpect(jsonPath("$.totalCommission").value(1234.56));
    }

    @Test
    void getProductConversions_success() throws Exception {
        ProductConversionResponse.ProductConversion pc1 =
                new ProductConversionResponse.ProductConversion();
        pc1.setProductId("P001");
        pc1.setConversionRate(0.1);

        ProductConversionResponse mockResponse = new ProductConversionResponse();
        mockResponse.setStartDate(START_DATE.atStartOfDay());
        mockResponse.setEndDate(END_DATE.atTime(23, 59, 59));
        mockResponse.setProducts(List.of(pc1));

        when(analyticsService.getProductConversions(eq(START_DATE.atStartOfDay()), eq(END_DATE.atTime(23, 59, 59))))
                .thenReturn(mockResponse);

        mockMvc.perform(get("/api/analytics/product-conversions")
                        .param("startDate", START_DATE.format(formatter))
                        .param("endDate", END_DATE.format(formatter))
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.products[0].productId").value("P001"))
                .andExpect(jsonPath("$.products[0].conversionRate").value(0.1));
    }

    @Test
    void getConversionRate_missingLandingPageCode_badRequest() throws Exception {
        mockMvc.perform(get("/api/analytics/conversion-rate")
                        .param("startDate", START_DATE.format(formatter))
                        .param("endDate", END_DATE.format(formatter))
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isBadRequest());
    }
}
