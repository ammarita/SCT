package lv.adaptivemedia.sct.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Index;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "actions", indexes = {
        @Index(name = "idx_tracking_id", columnList = "trackingId"),
        @Index(name = "idx_landing_code", columnList = "landingPageCode"),
        @Index(name = "idx_timestamp", columnList = "timestamp"),
        @Index(name = "idx_product_id", columnList = "productId")
})
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Action {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String trackingId;

    @Column(nullable = false)
    private String landingPageCode;

    @Column(nullable = false)
    private String actionType;

    @Column(nullable = false)
    private LocalDateTime timestamp;

    private String productId;

    private BigDecimal commissionAmount;

    @Column(unique = true, nullable = false)
    private String externalActionId;
}
