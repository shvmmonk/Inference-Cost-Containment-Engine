package Inference.Cost.Containment.Engine.demo.service;

import Inference.Cost.Containment.Engine.demo.dto.Message;
import Inference.Cost.Containment.Engine.demo.dto.GroqRequest;
import Inference.Cost.Containment.Engine.demo.dto.GroqResponse;
import Inference.Cost.Containment.Engine.demo.dto.Usage;

import Inference.Cost.Containment.Engine.demo.exception.GroqApiException;

import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.beans.factory.annotation.Qualifier;

import tools.jackson.databind.json.JsonMapper;
import tools.jackson.core.JacksonException;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.math.BigDecimal;
import java.util.List;

@Service
public class GroqService {

    private static final Logger logger =
            LoggerFactory.getLogger(GroqService.class);

    private final RestClient restClient;

    private final JsonMapper objectMapper;

    private final CostCalculationService costCalculationService;

    private final RetryService retryService;

    private final UsageTrackingService usageTrackingService;

    private final IdempotencyService idempotencyService;

    @Value("${groq.api.model}")
    private String model;

    public GroqService(

            @Qualifier("groqRestClient")
            RestClient groqRestClient,

            JsonMapper objectMapper,

            CostCalculationService costCalculationService,

            RetryService retryService,

            UsageTrackingService usageTrackingService,

            IdempotencyService idempotencyService) {

        this.restClient = groqRestClient;

        this.objectMapper = objectMapper;

        this.costCalculationService = costCalculationService;

        this.retryService = retryService;

        this.usageTrackingService = usageTrackingService;

        this.idempotencyService = idempotencyService;
    }

    public String generateResponse(

            String prompt,

            Integer maxTokens,

            String idempotencyKey) {

        return idempotencyService.execute(

                idempotencyKey,

                model,

                maxTokens,

                recordId -> generateAndTrack(
                        prompt,
                        maxTokens,
                        recordId
                )
        );
    }

    private String generateAndTrack(

            String prompt,

            Integer maxTokens,

            Long recordId) {

        Message message = new Message("user", prompt);

        GroqRequest request = new GroqRequest(

                model,

                List.of(message),

                maxTokens
        );

        String rawResponse = retryService.execute(
                () -> executeApiRequest(request)
        );

        if (rawResponse == null) {

            throw new IllegalStateException(
                    "Empty response from Groq API"
            );
        }

        try {

            GroqResponse response = objectMapper.readValue(

                    rawResponse,

                    GroqResponse.class
            );

            if (response == null) {

                throw new IllegalStateException(
                        "Invalid response from Groq API"
                );
            }

            if (!model.equals(response.getModel())) {

                throw new IllegalStateException(
                        "Unexpected response model"
                );
            }

            Usage usage = response.getUsage();

            validateUsage(usage);

            Integer reasoningTokens =
                    usage.getCompletionTokensDetails() != null

                    ? usage.getCompletionTokensDetails()
                           .getReasoningTokens()

                    : null;

            BigDecimal estimatedCost =
                    costCalculationService.calculateCost(

                            usage.getPromptTokens(),

                            usage.getCompletionTokens()
                    );

            usageTrackingService.completeRequest(

                    recordId,

                    response.getId(),

                    usage,

                    estimatedCost
            );

            logger.info("Inference Record ID: {}", recordId);

            logger.info("Model: {}", response.getModel());

            logger.info(
                    "Input tokens: {}",
                    usage.getPromptTokens()
            );

            logger.info(
                    "Completion tokens: {}",
                    usage.getCompletionTokens()
            );

            logger.info(
                    "Total tokens: {}",
                    usage.getTotalTokens()
            );

            logger.info(
                    "Reasoning tokens: {}",
                    reasoningTokens
            );

            logger.info(
                    "Estimated inference cost: ${}",
                    estimatedCost.toPlainString()
            );

            logger.info(
                    "Inference usage persisted successfully"
            );

        } catch (JacksonException e) {

            throw new IllegalStateException(
                    "Failed to parse Groq response", e
            );
        }

        return rawResponse;
    }

    private void validateUsage(Usage usage) {

        if (usage == null

                || usage.getPromptTokens() == null

                || usage.getCompletionTokens() == null

                || usage.getTotalTokens() == null) {

            throw new IllegalStateException(
                    "Incomplete token usage information"
            );
        }

        if (usage.getPromptTokens() < 0

                || usage.getCompletionTokens() < 0

                || usage.getTotalTokens() < 0) {

            throw new IllegalStateException(
                    "Invalid token usage information"
            );
        }

        long expectedTotal =
                (long) usage.getPromptTokens()
                + usage.getCompletionTokens();

        if (expectedTotal != usage.getTotalTokens()) {

            throw new IllegalStateException(
                    "Inconsistent token usage information"
            );
        }

        if (usage.getCompletionTokensDetails() != null) {

            Integer reasoningTokens =
                    usage.getCompletionTokensDetails()
                         .getReasoningTokens();

            if (reasoningTokens != null

                    && (reasoningTokens < 0

                    || reasoningTokens >
                       usage.getCompletionTokens())) {

                throw new IllegalStateException(
                        "Invalid reasoning token usage"
                );
            }
        }
    }

    private String executeApiRequest(GroqRequest request) {

        return restClient.post()

                .uri("/chat/completions")

                .body(request)

                .retrieve()

                .onStatus(

                        status -> !status.is2xxSuccessful(),

                        (httpRequest, httpResponse) -> {

                            int statusCode =
                                    httpResponse.getStatusCode()
                                                .value();

                            String retryAfter =
                                    httpResponse.getHeaders()
                                            .getFirst("Retry-After");

                            logger.warn(
                                    "Groq API returned HTTP {}",
                                    statusCode
                            );

                            throw new GroqApiException(

                                    statusCode,

                                    "Inference provider request failed",

                                    retryAfter
                            );
                        }
                )

                .body(String.class);
    }
}