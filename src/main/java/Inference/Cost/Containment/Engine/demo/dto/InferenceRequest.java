package Inference.Cost.Containment.Engine.demo.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Size;
public class InferenceRequest {

    @NotBlank(message = "Prompt cannot be empty")
    @Size(max = 10000,
          message = "Prompt is too long")
    private String prompt;

    @NotNull(message = "Max tokens is required")
    @Min(value = 1,
         message = "Max tokens must be at least 1")
    @Max(value = 4096,
         message = "Max tokens cannot exceed 4096")
    private Integer maxTokens;

    public InferenceRequest() {
    }

    public String getPrompt() {
        return prompt;
    }

    public void setPrompt(String prompt) {
        this.prompt = prompt;
    }

    public Integer getMaxTokens() {
        return maxTokens;
    }

    public void setMaxTokens(Integer maxTokens) {
        this.maxTokens = maxTokens;
    }
}