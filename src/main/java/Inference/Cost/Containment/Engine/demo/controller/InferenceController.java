package Inference.Cost.Containment.Engine.demo.controller;

import Inference.Cost.Containment.Engine.demo.dto.InferenceRequest;
import Inference.Cost.Containment.Engine.demo.service.GroqService;
import Inference.Cost.Containment.Engine.demo.service.IdempotencyService;

import org.springframework.web.bind.annotation.*;
import org.springframework.http.MediaType;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/inference")
public class InferenceController {

    private final GroqService groqService;
    private final IdempotencyService idempotencyService;

    public InferenceController(
            GroqService groqService,
            IdempotencyService idempotencyService) {

        this.groqService = groqService;
        this.idempotencyService = idempotencyService;
    }

    @PostMapping(
            value = "/generate",
            produces = MediaType.APPLICATION_JSON_VALUE
    )
    public String generate(

            @Valid @RequestBody InferenceRequest request,

            @RequestHeader(
                    value = "Idempotency-Key",
                    required = false
            )
            String idempotencyKey) {

        return idempotencyService.execute(

                idempotencyKey,

                () -> groqService.generateResponse(
                        request.getPrompt(),
                        request.getMaxTokens()
                )
        );
    }
}