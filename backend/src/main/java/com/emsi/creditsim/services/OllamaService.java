package com.emsi.creditsim.services;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;
import java.util.HashMap;
import java.util.Map;

@Service
public class OllamaService {

    private final RestTemplate restTemplate = new RestTemplate();

    // Configurables via application.properties / variables d'environnement OLLAMA_URL et OLLAMA_MODEL
    @Value("${ollama.url:http://localhost:11434}")
    private String ollamaUrl;

    @Value("${ollama.model:llama3}")
    private String ollamaModel;

    public String demanderAnalyseIA(String prompt) {
        Map<String, Object> request = new HashMap<>();
        request.put("model", ollamaModel); // Assure-toi d'avoir ce modèle dans Ollama
        request.put("prompt", prompt);
        request.put("stream", false);

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        HttpEntity<Map<String, Object>> entity = new HttpEntity<>(request, headers);

        try {
            ResponseEntity<Map> response = restTemplate.postForEntity(ollamaUrl + "/api/generate", entity, Map.class);
            return (String) response.getBody().get("response");
        } catch (Exception e) {
            return "Erreur : Impossible de contacter l'IA. Vérifiez qu'Ollama est lancé.";
        }
    }
}