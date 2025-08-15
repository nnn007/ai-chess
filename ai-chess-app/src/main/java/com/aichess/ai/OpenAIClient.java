package com.aichess.ai;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.apache.http.HttpEntity;
import org.apache.http.client.methods.CloseableHttpResponse;
import org.apache.http.client.methods.HttpPost;
import org.apache.http.entity.StringEntity;
import org.apache.http.impl.client.CloseableHttpClient;
import org.apache.http.impl.client.HttpClients;
import org.apache.http.util.EntityUtils;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class OpenAIClient {
    
    @Value("${openai.api.key}")
    private String apiKey;
    
    @Value("${openai.api.base-url}")
    private String baseUrl;
    
    private final ObjectMapper objectMapper = new ObjectMapper();
    
    public String generateChatCompletion(String model, List<Map<String, String>> messages, 
                                       double temperature, int maxTokens) throws IOException {
        
        Map<String, Object> requestBody = new HashMap<>();
        requestBody.put("model", model);
        requestBody.put("messages", messages);
        requestBody.put("temperature", temperature);
        requestBody.put("max_tokens", maxTokens);
        
        String jsonRequest = objectMapper.writeValueAsString(requestBody);
        
        try (CloseableHttpClient httpClient = HttpClients.createDefault()) {
            HttpPost httpPost = new HttpPost(baseUrl + "/chat/completions");
            httpPost.setHeader("Content-Type", "application/json");
            httpPost.setHeader("Authorization", "Bearer " + apiKey);
            httpPost.setEntity(new StringEntity(jsonRequest));
            
            try (CloseableHttpResponse response = httpClient.execute(httpPost)) {
                HttpEntity entity = response.getEntity();
                String responseBody = EntityUtils.toString(entity);
                
                if (response.getStatusLine().getStatusCode() != 200) {
                    throw new IOException("OpenAI API error: " + responseBody);
                }
                
                JsonNode jsonResponse = objectMapper.readTree(responseBody);
                JsonNode choices = jsonResponse.get("choices");
                
                if (choices != null && choices.size() > 0) {
                    JsonNode message = choices.get(0).get("message");
                    if (message != null) {
                        JsonNode content = message.get("content");
                        if (content != null) {
                            return content.asText();
                        }
                    }
                }
                
                throw new IOException("Invalid response format from OpenAI API");
            }
        }
    }
    
    public String generateChessMove(String prompt, String model) throws IOException {
        List<Map<String, String>> messages = List.of(
            Map.of("role", "system", "content", 
                "You are a chess AI. Respond only with valid chess moves in algebraic notation (e.g., 'e4', 'Nf3', 'O-O'). " +
                "Do not include any explanation or additional text."),
            Map.of("role", "user", "content", prompt)
        );
        
        return generateChatCompletion(model, messages, 0.7, 10);
    }
}

