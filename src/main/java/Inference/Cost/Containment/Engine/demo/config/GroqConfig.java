package Inference.Cost.Containment.Engine.demo.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.client.RestClient;

@Configuration 
public class GroqConfig {
    @Value ("${groq.api.base-url}")
    private String baseUrl;

    @Value ("${groq.api.key}")
    private String apiKey;

    @Value ("${groq.api.model}")
    private String model;

    @Bean 
    public RestClient groqRestClient(){
        return RestClient.builder()
                  .baseUrl(baseUrl)
                  .defaultHeader("Authorization", "Bearer " + apiKey)
                  .defaultHeader("Content-Type","application/json")
                  .build();
    }
}
