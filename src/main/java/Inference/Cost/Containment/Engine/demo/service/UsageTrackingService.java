package Inference.Cost.Containment.Engine.demo.service;

import Inference.Cost.Containment.Engine.demo.dto.Usage;
import Inference.Cost.Containment.Engine.demo.dto.UsageSummaryResponse;
import Inference.Cost.Containment.Engine.demo.dto.UsageRecordResponse;

import Inference.Cost.Containment.Engine.demo.entity.InferenceRecord;
import Inference.Cost.Containment.Engine.demo.entity.InferenceStatus;

import Inference.Cost.Containment.Engine.demo.repository.InferenceRecordRepository;

import Inference.Cost.Containment.Engine.demo.exception.DuplicateRequestException;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.PageRequest;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;

@Service
public class UsageTrackingService {

    private final InferenceRecordRepository repository;

    public UsageTrackingService(
            InferenceRecordRepository repository) {

        this.repository = repository;
    }

    // Register request before external API execution

    public Long startRequest(
            String idempotencyKeyHash,
            String model,
            Integer maxCompletionTokens) {

        InferenceRecord record = new InferenceRecord(

                idempotencyKeyHash,
                model,
                maxCompletionTokens
        );

        try {

            return repository.saveAndFlush(record)
                    .getId();

        } catch (DataIntegrityViolationException e) {

            if (repository.existsByIdempotencyKeyHash(
                    idempotencyKeyHash)) {

                throw new DuplicateRequestException(
                        "Request with this idempotency key already exists"
                );
            }

            throw e;
        }
    }

    // Persist actual usage after successful inference

    @Transactional
    public void completeRequest(
            Long recordId,
            String providerRequestId,
            Usage usage,
            BigDecimal estimatedCost) {

        InferenceRecord record = repository
                .findById(recordId)
                .orElseThrow(() ->
                        new IllegalStateException(
                                "Inference record not found"
                        )
                );

        Integer reasoningTokens =
                usage.getCompletionTokensDetails() != null

                ? usage.getCompletionTokensDetails()
                       .getReasoningTokens()

                : null;

        BigDecimal storedCost = estimatedCost.setScale(
                12,
                RoundingMode.UNNECESSARY
        );

        record.markSuccess(

                providerRequestId,

                usage.getPromptTokens(),

                usage.getCompletionTokens(),

                reasoningTokens,

                usage.getTotalTokens(),

                storedCost
        );

        repository.saveAndFlush(record);
    }

    // Record failure without assuming zero cost

    @Transactional
    public void markFailedOrUnknown(Long recordId) {

        InferenceRecord record = repository
                .findById(recordId)
                .orElseThrow(() ->
                        new IllegalStateException(
                                "Inference record not found"
                        )
                );

        record.markFailedOrUnknown();

        repository.saveAndFlush(record);
    }

    // Aggregate usage summary

    @Transactional(readOnly = true)
    public UsageSummaryResponse getUsageSummary() {

        long successful = repository.countByStatus(
                InferenceStatus.SUCCESS
        );

        long processing = repository.countByStatus(
                InferenceStatus.PROCESSING
        );

        long failed = repository.countByStatus(
                InferenceStatus.FAILED_OR_UNKNOWN
        );

        InferenceRecordRepository.UsageTotals totals =
                repository.calculateUsageTotals(
                        InferenceStatus.SUCCESS
                );

        return new UsageSummaryResponse(

                successful + processing + failed,

                successful,

                processing,

                failed,

                zeroIfNull(totals.getInputTokens()),

                zeroIfNull(totals.getCompletionTokens()),

                zeroIfNull(totals.getTotalTokens()),

                totals.getEstimatedCost() != null

                        ? totals.getEstimatedCost()

                        : BigDecimal.ZERO
        );
    }

    // Retrieve recent request records

    @Transactional(readOnly = true)
    public List<UsageRecordResponse> getRecentRecords(
            int limit) {

        if (limit < 1 || limit > 100) {

            throw new IllegalArgumentException(
                    "Limit must be between 1 and 100"
            );
        }

        return repository
                .findAllByOrderByIdDesc(
                        PageRequest.of(0, limit)
                )
                .stream()
                .map(UsageRecordResponse::from)
                .toList();
    }

    private long zeroIfNull(Long value) {

        return value == null ? 0L : value;
    }
}