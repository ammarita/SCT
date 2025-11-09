package lv.adaptivemedia.sct.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import java.time.LocalDateTime;
import java.util.List;

@Data
@Schema(description = "Product conversion response containing all products with their conversion rates")
public class ProductConversionResponse {

    @Schema(description = "Start of the date range", example = "2025-11-01T00:00:00")
    private LocalDateTime startDate;

    @Schema(description = "End of the date range", example = "2025-11-30T23:59:59")
    private LocalDateTime endDate;

    @Schema(description = "List of products with their conversion metrics")
    private List<ProductConversion> products;

    @Data
    @Schema(description = "Individual product conversion metrics")
    public static class ProductConversion {

        @Schema(description = "Product identificator", example = "Premium Widget")
        private String productId;

        @Schema(description = "Number of visits for this product", example = "450")
        private long visitCount;

        @Schema(description = "Number of purchases for this product", example = "89")
        private long purchaseCount;

        @Schema(description = "Conversion rate for this product", example = "0.1978")
        private double conversionRate;
    }
}