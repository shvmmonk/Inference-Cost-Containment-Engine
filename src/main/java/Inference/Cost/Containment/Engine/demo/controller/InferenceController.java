package Inference.Cost.Containment.Engine.demo.controller;

import Inference.Cost.Containment.Engine.demo.dto.InferenceRequest;
import Inference.Cost.Containment.Engine.demo.service.GroqService;

import org.springframework.web.bind.annotation.*;
import org.springframework.http.MediaType;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/inference")
public class InferenceController {

    private final GroqService groqService;

    public InferenceController(GroqService groqService) {
        this.groqService = groqService;
    }

    @PostMapping(
        value = "/generate",
        produces = MediaType.APPLICATION_JSON_VALUE
    )
    public String generate(
            @Valid @RequestBody InferenceRequest request) {

        return groqService.generateResponse(
                request.getPrompt(),
                request.getMaxTokens()
        );
    }
}