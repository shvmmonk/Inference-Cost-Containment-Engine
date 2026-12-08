package Inference.Cost.Containment.Engine.demo.dto;

import java.util.List;
import com.fasterxml.jackson.annotation.JsonProperty;

public class GroqRequest {

    private String model;
    private List<Message> messages;

    @JsonProperty("max_completion_tokens")
    private Integer maxCompletionTokens;

    public GroqRequest() {
    }

    public GroqRequest(String model,
                       List<Message> messages,
                       Integer maxCompletionTokens) {

        this.model = model;
        this.messages = messages;
        this.maxCompletionTokens = maxCompletionTokens;
    }

    public String getModel() {
        return model;
    }

    public void setModel(String model) {
        this.model = model;
    }

    public List<Message> getMessages() {
        return messages;
    }

    public void setMessages(List<Message> messages) {
        this.messages = messages;
    }

    public Integer getMaxCompletionTokens() {
        return maxCompletionTokens;
    }

    public void setMaxCompletionTokens(Integer maxCompletionTokens) {
        this.maxCompletionTokens = maxCompletionTokens;
    }
}