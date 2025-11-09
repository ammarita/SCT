package lv.adaptivemedia.sct.repository;

import lv.adaptivemedia.sct.domain.Action;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface ActionRepository extends JpaRepository<Action, Long> {

    Optional<Action> findByExternalActionId(String externalActionId);

    @Query("SELECT COUNT(a) FROM Action a WHERE a.landingPageCode = :code " +
            "AND a.actionType = :type AND a.timestamp BETWEEN :start AND :end")
    long countByLandingPageAndTypeAndDateRange(
            @Param("code") String code,
            @Param("type") String type,
            @Param("start") LocalDateTime start,
            @Param("end") LocalDateTime end
    );

    @Query("SELECT COALESCE(SUM(a.commissionAmount), 0) FROM Action a " +
            "WHERE a.landingPageCode = :code AND a.actionType = 'PURCHASE' " +
            "AND a.timestamp BETWEEN :start AND :end")
    java.math.BigDecimal sumCommissionByLandingPageAndDateRange(
            @Param("code") String code,
            @Param("start") LocalDateTime start,
            @Param("end") LocalDateTime end
    );

    @Query("SELECT DISTINCT a.productId FROM Action a " +
            "WHERE a.productId IS NOT NULL AND a.timestamp BETWEEN :start AND :end")
    List<String> findDistinctProductIdsByDateRange(
            @Param("start") LocalDateTime start,
            @Param("end") LocalDateTime end
    );

    @Query("SELECT COUNT(a) FROM Action a WHERE a.productId = :productId " +
            "AND a.actionType = :type AND a.timestamp BETWEEN :start AND :end")
    long countByProductAndTypeAndDateRange(
            @Param("productId") String productId,
            @Param("type") String type,
            @Param("start") LocalDateTime start,
            @Param("end") LocalDateTime end
    );
}
