package lv.adaptivemedia.sct.dto;

import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
public class JunoActionResponse {
    private Long id;
    private String trackingId;

    private LocalDateTime visitDate;
    private LocalDateTime saleDate;
    private BigDecimal salePrice;
    private String product;
    private BigDecimal commissionAmount;

    public String getType() {
        return saleDate != null ? "PURCHASE" : "VISIT";
    }

    public LocalDateTime getTimestamp() {
        return visitDate;
    }
}