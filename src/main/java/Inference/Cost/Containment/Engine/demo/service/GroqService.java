package Inference.Cost.Containment.Engine.demo.service;

import Inference.Cost.Containment.Engine.demo.dto.Message;
import Inference.Cost.Containment.Engine.demo.dto.GroqRequest;

import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;
import org.springframework.beans.factory.annotation.Value;

import java.util.List;

@Service
public class GroqService {

    private final RestClient restClient;

    @Value("${groq.api.model}")
    private String model;

    public GroqService(RestClient groqRestClient) {
        this.restClient = groqRestClient;
    }

    public String generateResponse(String prompt,
                                   Integer maxTokens) {

        Message message = new Message("user", prompt);

        GroqRequest request = new GroqRequest(
                model,
                List.of(message),
                maxTokens
        );

        return restClient.post()
                .uri("/chat/completions")
                .body(request)
                .retrieve()
                .body(String.class);
    }
}