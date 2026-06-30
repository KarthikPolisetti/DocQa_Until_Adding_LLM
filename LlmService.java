package com.portfolio.docqa.service;


import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpEntity;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;
import org.springframework.http.HttpHeaders;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class LlmService {

    @Value("${GEMINI_API_KEY}")
    private String apiKey;

    private final RestTemplate restTemplate=new RestTemplate();

    public  String generateAnswer(String question, List<String> contextChunks){
        String context=String.join("\n\n---\n\n",contextChunks);

        String systemPromptText = """
            You are a precise document assistant.
            Answer questions ONLY using the provided context.
            If the answer is not present in the context, respond with exactly:
            "I cannot find the answer to this question in the provided document."
            Never use outside knowledge. Never guess. Never make up information.
            """;

        String userPromptText="Context:\n"+context +"\n\nQuestion: "+question;

        String url = "https://generativelanguage.googleapis.com/v1beta/models/gemini-1.5-flash:generateContent?key=" + apiKey;


        HttpHeaders headers=new HttpHeaders();

        headers.setContentType(MediaType.APPLICATION_JSON);

        Map<String,Object> requestBody=new HashMap<>();

        requestBody.put("systemInstruction", Map.of("parts", List.of(Map.of("text", systemPromptText))));

        // 2. User Prompt (Context + Question)
        requestBody.put("contents", List.of(Map.of("parts", List.of(Map.of("text", userPromptText)))));


        requestBody.put("generationConfig", Map.of(
                "temperature", 0.1,
                "maxOutputTokens", 500
        ));

        HttpEntity<Map<String, Object>> request = new HttpEntity<>(requestBody, headers);


        try{
            ResponseEntity<Map> response=restTemplate.postForEntity(url,request,Map.class);

            Map<String,Object> responseBody=response.getBody();
            List<Map<String, Object>> candidates = (List<Map<String, Object>>) responseBody.get("candidates");
            Map<String, Object> content = (Map<String, Object>) candidates.get(0).get("content");
            List<Map<String, Object>> parts = (List<Map<String, Object>>) content.get("parts");

            return (String) parts.get(0).get("text");

        }

        catch(Exception e){
            throw new RuntimeException("Failed to generate answer from LLM:"+e.getMessage());
        }






    }


}
