package Inference.Cost.Containment.Engine.demo.service;

import org.springframework.stereotype.Service;
import org.springframework.beans.factory.annotation.Value;

import java.math.BigDecimal;

@Service
public class CostCalculationService {

    @Value("${groq.pricing.input-per-million}")
    private BigDecimal inputPrice;

    @Value("${groq.pricing.output-per-million}")
    private BigDecimal outputPrice;

    public BigDecimal calculateCost(
            Integer inputTokens,
            Integer completionTokens) {

        if (inputTokens == null ||
            completionTokens == null ||
            inputTokens < 0 ||
            completionTokens < 0) {

            throw new IllegalArgumentException(
                    "Invalid token usage"
            );
        }

        BigDecimal inputCost = inputPrice
                .multiply(BigDecimal.valueOf(inputTokens))
                .movePointLeft(6);

        BigDecimal outputCost = outputPrice
                .multiply(BigDecimal.valueOf(completionTokens))
                .movePointLeft(6);

        return inputCost.add(outputCost);
    }
}