package Inference.Cost.Containment.Engine.demo.dto;

import Inference.Cost.Containment.Engine.demo.entity.InferenceRecord;
import Inference.Cost.Containment.Engine.demo.entity.InferenceStatus;

import java.math.BigDecimal;
import java.time.Instant;

public record UsageRecordResponse(

        Long id,

        String providerRequestId,

        String model,

        Integer maxCompletionTokens,

        Integer inputTokens,

        Integer completionTokens,

        Integer reasoningTokens,

        Integer totalTokens,

        BigDecimal estimatedCostUsd,

        InferenceStatus status,

        Instant createdAt,

        Instant completedAt

) {

    public static UsageRecordResponse from(
            InferenceRecord record) {

        return new UsageRecordResponse(

                record.getId(),

                record.getProviderRequestId(),

                record.getModel(),

                record.getMaxCompletionTokens(),

                record.getInputTokens(),

                record.getCompletionTokens(),

                record.getReasoningTokens(),

                record.getTotalTokens(),

                record.getEstimatedCost(),

                record.getStatus(),

                record.getCreatedAt(),

                record.getCompletedAt()
        );
    }
}