package Inference.Cost.Containment.Engine.demo.entity;

import jakarta.persistence.*;

import java.math.BigDecimal;
import java.time.Instant;

@Entity
@Table(
        name = "inference_records",
        uniqueConstraints = {
                @UniqueConstraint(
                        name = "uk_inference_idempotency_key",
                        columnNames = "idempotency_key_hash"
                )
        }
)
public class InferenceRecord {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "idempotency_key_hash",
            nullable = false,
            length = 64,
            updatable = false)
    private String idempotencyKeyHash;

    @Column(name = "provider_request_id")
    private String providerRequestId;

    @Column(nullable = false)
    private String model;

    @Column(nullable = false)
    private Integer maxCompletionTokens;

    private Integer inputTokens;

    private Integer completionTokens;

    private Integer reasoningTokens;

    private Integer totalTokens;

    @Column(precision = 24, scale = 12)
    private BigDecimal estimatedCost;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 32)
    private InferenceStatus status;

    @Column(nullable = false, updatable = false)
    private Instant createdAt;

    private Instant completedAt;

    protected InferenceRecord() {
    }

    public InferenceRecord(
            String idempotencyKeyHash,
            String model,
            Integer maxCompletionTokens) {

        this.idempotencyKeyHash = idempotencyKeyHash;
        this.model = model;
        this.maxCompletionTokens = maxCompletionTokens;
        this.status = InferenceStatus.PROCESSING;
        this.createdAt = Instant.now();
    }

    public void markSuccess(
            String providerRequestId,
            Integer inputTokens,
            Integer completionTokens,
            Integer reasoningTokens,
            Integer totalTokens,
            BigDecimal estimatedCost) {

        if (status != InferenceStatus.PROCESSING) {
            throw new IllegalStateException(
                    "Request is not in processing state"
            );
        }

        this.providerRequestId = providerRequestId;
        this.inputTokens = inputTokens;
        this.completionTokens = completionTokens;
        this.reasoningTokens = reasoningTokens;
        this.totalTokens = totalTokens;
        this.estimatedCost = estimatedCost;
        this.status = InferenceStatus.SUCCESS;
        this.completedAt = Instant.now();
    }

    public void markFailedOrUnknown() {

        if (status == InferenceStatus.PROCESSING) {

            this.status =
                    InferenceStatus.FAILED_OR_UNKNOWN;

            this.completedAt = Instant.now();
        }
    }

    public Long getId() {
        return id;
    }

    public String getProviderRequestId() {
        return providerRequestId;
    }

    public String getModel() {
        return model;
    }

    public Integer getMaxCompletionTokens() {
        return maxCompletionTokens;
    }

    public Integer getInputTokens() {
        return inputTokens;
    }

    public Integer getCompletionTokens() {
        return completionTokens;
    }

    public Integer getReasoningTokens() {
        return reasoningTokens;
    }

    public Integer getTotalTokens() {
        return totalTokens;
    }

    public BigDecimal getEstimatedCost() {
        return estimatedCost;
    }

    public InferenceStatus getStatus() {
        return status;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public Instant getCompletedAt() {
        return completedAt;
    }
}