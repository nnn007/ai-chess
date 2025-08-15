package com.aichess.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenAIConfig {
    
    @Value("${openai.api.key}")
    private String apiKey;
    
    @Value("${openai.api.base-url}")
    private String baseUrl;
    
    public String getApiKey() {
        return apiKey;
    }
    
    public String getBaseUrl() {
        return baseUrl;
    }
    
    public boolean isConfigured() {
        return apiKey != null && !apiKey.isEmpty() && 
               !apiKey.equals("your-openai-api-key-here") &&
               baseUrl != null && !baseUrl.isEmpty();
    }
}

