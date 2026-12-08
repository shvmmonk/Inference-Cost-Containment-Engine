package Inference.Cost.Containment.Engine.demo.repository;

import Inference.Cost.Containment.Engine.demo.entity.InferenceRecord;
import Inference.Cost.Containment.Engine.demo.entity.InferenceStatus;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.data.domain.Pageable;

import java.math.BigDecimal;
import java.util.List;

public interface InferenceRecordRepository
        extends JpaRepository<InferenceRecord, Long> {

    boolean existsByIdempotencyKeyHash(
            String idempotencyKeyHash
    );

    long countByStatus(InferenceStatus status);

    List<InferenceRecord> findAllByOrderByIdDesc(
            Pageable pageable
    );

    @Query("""
            SELECT
                SUM(r.inputTokens) AS inputTokens,
                SUM(r.completionTokens) AS completionTokens,
                SUM(r.totalTokens) AS totalTokens,
                SUM(r.estimatedCost) AS estimatedCost
            FROM InferenceRecord r
            WHERE r.status = :status
            """)
    UsageTotals calculateUsageTotals(
            @Param("status") InferenceStatus status
    );

    interface UsageTotals {

        Long getInputTokens();

        Long getCompletionTokens();

        Long getTotalTokens();

        BigDecimal getEstimatedCost();
    }
}