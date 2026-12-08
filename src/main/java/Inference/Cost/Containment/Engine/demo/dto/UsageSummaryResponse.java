package Inference.Cost.Containment.Engine.demo.dto;

import java.math.BigDecimal;

public record UsageSummaryResponse(

        long totalRequests,

        long successfulRequests,

        long processingRequests,

        long failedOrUnknownRequests,

        long totalInputTokens,

        long totalCompletionTokens,

        long totalTokens,

        BigDecimal totalEstimatedCostUsd

) {
}