package lv.adaptivemedia.sct.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@Schema(description = "Conversion rate response containing visit and purchase statistics")
public class ConversionRateResponse {

    @Schema(description = "Landing page code", example = "ABB")
    private String landingPageCode;

    @Schema(description = "Start of the date range", example = "2025-11-01T00:00:00")
    private LocalDateTime startDate;

    @Schema(description = "End of the date range", example = "2025-11-30T23:59:59")
    private LocalDateTime endDate;

    @Schema(description = "Total number of visits", example = "1250")
    private long visitCount;

    @Schema(description = "Total number of purchases", example = "187")
    private long purchaseCount;

    @Schema(description = "Conversion rate (purchases/visits)", example = "0.1496")
    private double conversionRate;
}