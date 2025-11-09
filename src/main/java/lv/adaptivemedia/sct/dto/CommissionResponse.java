package lv.adaptivemedia.sct.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@Schema(description = "Commission response containing total commission earned")
public class CommissionResponse {

    @Schema(description = "Landing page code", example = "TBS")
    private String landingPageCode;

    @Schema(description = "Start of the date range", example = "2025-11-01T00:00:00")
    private LocalDateTime startDate;

    @Schema(description = "End of the date range", example = "2025-11-30T23:59:59")
    private LocalDateTime endDate;

    @Schema(description = "Total commission amount in currency", example = "12567.89")
    private BigDecimal totalCommission;
}