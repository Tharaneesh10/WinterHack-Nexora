
package com.andaazse.backend.controller;

import com.andaazse.backend.model.RecipeRequest;
import com.andaazse.backend.service.GroqTranscribeService;

import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/recipes")
@CrossOrigin(origins = "http://localhost:5173")
public class RecipeController {

    private final GroqTranscribeService groqTranscribeService;

    public RecipeController(GroqTranscribeService groqTranscribeService) {
        this.groqTranscribeService = groqTranscribeService;
    }

    @PostMapping("/generate")
    public Map<String, Object> generateRecipe(
            @RequestBody RecipeRequest request) {

        if (request.transcript() == null ||
                request.transcript().isBlank()) {
            throw new IllegalArgumentException("Transcript cannot be empty");
        }

        return groqTranscribeService.generateRecipe(request.transcript());
    }
}
