package Inference.Cost.Containment.Engine.demo.service;

import Inference.Cost.Containment.Engine.demo.dto.Message;
import Inference.Cost.Containment.Engine.demo.dto.GroqRequest;
import Inference.Cost.Containment.Engine.demo.dto.GroqResponse;
import Inference.Cost.Containment.Engine.demo.dto.Usage;
import Inference.Cost.Containment.Engine.demo.exception.GroqApiException;

import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;
import org.springframework.beans.factory.annotation.Value;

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

    @Value("${groq.api.model}")
    private String model;

    public GroqService(
            RestClient groqRestClient,
            JsonMapper objectMapper,
            CostCalculationService costCalculationService,
            RetryService retryService) {

        this.restClient = groqRestClient;
        this.objectMapper = objectMapper;
        this.costCalculationService = costCalculationService;
        this.retryService = retryService;
    }

    public String generateResponse(String prompt,
                                   Integer maxTokens) {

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

            Usage usage = response.getUsage();

            if (usage == null) {

                throw new IllegalStateException(
                        "Token usage information missing"
                );
            }

            Integer reasoningTokens =
                    usage.getCompletionTokensDetails() != null
                    ? usage.getCompletionTokensDetails()
                           .getReasoningTokens()
                    : null;

            logger.info("Model: {}", response.getModel());

            logger.info("Input tokens: {}",
                    usage.getPromptTokens());

            logger.info("Completion tokens: {}",
                    usage.getCompletionTokens());

            logger.info("Total tokens: {}",
                    usage.getTotalTokens());

            logger.info("Reasoning tokens: {}",
                    reasoningTokens);

            BigDecimal estimatedCost =
                    costCalculationService.calculateCost(
                            usage.getPromptTokens(),
                            usage.getCompletionTokens()
                    );

            logger.info("Estimated inference cost: ${}",
                    estimatedCost.toPlainString());

        } catch (JacksonException e) {

            throw new IllegalStateException(
                    "Failed to parse Groq response", e
            );
        }

        return rawResponse;
    }

    private String executeApiRequest(GroqRequest request) {

        return restClient.post()
                .uri("/chat/completions")
                .body(request)
                .retrieve()
                .onStatus(
                        status -> status.isError(),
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