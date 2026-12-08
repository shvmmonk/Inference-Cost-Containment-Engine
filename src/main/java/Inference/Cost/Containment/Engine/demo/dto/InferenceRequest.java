package Inference.Cost.Containment.Engine.demo.dto;

public class InferenceRequest {

    private String prompt;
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