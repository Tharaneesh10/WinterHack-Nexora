
package com.andaazse.backend.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.converter.StringHttpMessageConverter;
import org.springframework.stereotype.Service;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.client.RestTemplate;

import java.util.Map;

import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;

import java.nio.charset.StandardCharsets;

@Service
public class GroqTranscribeService {

    @Value("${groq.api.key}")
    private String apiKey;

    private final RestTemplate restTemplate = createRestTemplate();

    private static RestTemplate createRestTemplate() {
        RestTemplate template = new RestTemplate();

        template.getMessageConverters().stream()
                .filter(StringHttpMessageConverter.class::isInstance)
                .map(StringHttpMessageConverter.class::cast)
                .forEach(converter ->
                        converter.setDefaultCharset(StandardCharsets.UTF_8));

        return template;
    }

    // Step 1: Transcribe audio in its original language
    public String transcribeAudio(byte[] audioBytes, String filename) {

        HttpHeaders headers = new HttpHeaders();
        headers.setBearerAuth(apiKey);
        headers.setContentType(MediaType.MULTIPART_FORM_DATA);

        ByteArrayResource audioResource = new ByteArrayResource(audioBytes) {
            @Override
            public String getFilename() {
                return filename;
            }
        };

        MultiValueMap<String, Object> body = new LinkedMultiValueMap<>();
        body.add("file", audioResource);
        body.add("model", "whisper-large-v3-turbo");
        body.add("response_format", "json");

        HttpEntity<MultiValueMap<String, Object>> request =
                new HttpEntity<>(body, headers);

        org.springframework.http.ResponseEntity<byte[]> response =
                restTemplate.postForEntity(
                        "https://api.groq.com/openai/v1/audio/transcriptions",
                        request,
                        byte[].class
                );

        byte[] responseBytes = response.getBody();

        if (responseBytes == null) {
            throw new RuntimeException("Empty response from Groq");
        }

        try {
            ObjectMapper mapper = new ObjectMapper();

            String rawJson = new String(
                    responseBytes, StandardCharsets.UTF_8);

            JsonNode root = mapper.readTree(rawJson);

            JsonNode textNode = root.get("text");

            if (textNode == null) {
                throw new RuntimeException("Transcript field missing");
            }

            String transcript = textNode.asText();

            System.out.println("ORIGINAL TRANSCRIPT: " + transcript);

            return transcript;

        } catch (Exception e) {
            throw new RuntimeException(
                    "Transcription parsing failed: " + e.getMessage(), e);
        }
    }

    // Step 2: Translate original transcript into English
    public String translateToEnglish(String originalText) {

        HttpHeaders headers = new HttpHeaders();
        headers.setBearerAuth(apiKey);
        headers.setContentType(MediaType.APPLICATION_JSON);

        try {
            ObjectMapper mapper = new ObjectMapper();

            var requestBody = mapper.createObjectNode();

            requestBody.put("model", "openai/gpt-oss-120b");

            var messages = requestBody.putArray("messages");

            messages.addObject()
                    .put("role", "system")
                    .put("content",
                            "Translate the provided text into clear, natural English. "
                            + "Return only the English translation.");

            messages.addObject()
                    .put("role", "user")
                    .put("content", originalText);

            requestBody.put("temperature", 0.2);

            HttpEntity<String> request = new HttpEntity<>(
                    mapper.writeValueAsString(requestBody),
                    headers
            );

            String response = restTemplate.postForObject(
                    "https://api.groq.com/openai/v1/chat/completions",
                    request,
                    String.class
            );

            JsonNode root = mapper.readTree(response);

            String translation = root.path("choices")
                    .get(0)
                    .path("message")
                    .path("content")
                    .asText();

            System.out.println("ENGLISH TRANSLATION: " + translation);

            return translation;

        } catch (Exception e) {
            throw new RuntimeException(
                    "English translation failed: " + e.getMessage(), e);
        }
    }



    // Step 3: Generate a structured recipe from English transcript
    public Map<String, Object> generateRecipe(String transcript) {

        HttpHeaders headers = new HttpHeaders();
        headers.setBearerAuth(apiKey);
        headers.setContentType(MediaType.APPLICATION_JSON);

        try {
            ObjectMapper mapper = new ObjectMapper();

            var requestBody = mapper.createObjectNode();

            requestBody.put("model", "openai/gpt-oss-120b");

            var messages = requestBody.putArray("messages");

            messages.addObject()
                    .put("role", "system")
                    .put("content",
                            "You are an expert cooking assistant. "
                            + "Convert the user's cooking transcript into a structured recipe. "
                            + "Return ONLY valid JSON with these exact keys: "
                            + "status, recipeName, ingredients, steps, specialTips. "
                            + "status must be success. "
                            + "recipeName must be a string. "
                            + "ingredients must be an array of objects with name and quantity. "
                            + "steps must be an array of objects with stepNumber and instruction. "
                            + "specialTips must be an array of strings. "
                            + "Do not invent ingredients unnecessarily. "
                            + "Use reasonable estimates when quantities are not mentioned.");

            messages.addObject()
                    .put("role", "user")
                    .put("content", transcript);

            requestBody.put("temperature", 0.3);

            HttpEntity<String> request = new HttpEntity<>(
                    mapper.writeValueAsString(requestBody),
                    headers
            );

            String response = restTemplate.postForObject(
                    "https://api.groq.com/openai/v1/chat/completions",
                    request,
                    String.class
            );

            JsonNode root = mapper.readTree(response);

            String recipeJson = root.path("choices")
                    .get(0)
                    .path("message")
                    .path("content")
                    .asText();

            JsonNode recipeNode = mapper.readTree(recipeJson);

            @SuppressWarnings("unchecked")
            Map<String, Object> recipe =
                    mapper.readValue(recipeJson, Map.class);

            System.out.println("GENERATED RECIPE: " + recipeNode);

            return recipe;

        } catch (Exception e) {
            throw new RuntimeException(
                    "Recipe generation failed: " + e.getMessage(), e);
        }
    }

}
