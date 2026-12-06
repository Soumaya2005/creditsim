package com.emsi.creditsim.services;

import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;
import java.util.HashMap;
import java.util.Map;

@Service
public class OllamaService {

    private final RestTemplate restTemplate = new RestTemplate();
    private final String OLLAMA_URL = "http://localhost:11434/api/generate";

    public String demanderAnalyseIA(String prompt) {
        Map<String, Object> request = new HashMap<>();
        request.put("model", "llama3"); // Assure-toi d'avoir ce modèle dans Ollama
        request.put("prompt", prompt);
        request.put("stream", false);

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        HttpEntity<Map<String, Object>> entity = new HttpEntity<>(request, headers);

        try {
            ResponseEntity<Map> response = restTemplate.postForEntity(OLLAMA_URL, entity, Map.class);
            return (String) response.getBody().get("response");
        } catch (Exception e) {
            return "Erreur : Impossible de contacter l'IA. Vérifiez qu'Ollama est lancé.";
        }
    }
}