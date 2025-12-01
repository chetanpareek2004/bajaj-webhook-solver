package com.example.bajaj.service;

import com.example.bajaj.model.GenerateWebhookResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.util.Map;

@Service
public class WebhookService {
    private final RestTemplate restTemplate;
    private final Logger log = LoggerFactory.getLogger(WebhookService.class);

    @Value("${app.api.generateWebhook}")
    private String generateWebhookUrl;

    @Value("${app.api.testWebhook}")
    private String testWebhookUrl;

    public WebhookService(RestTemplate restTemplate) {
        this.restTemplate = restTemplate;
    }

    public GenerateWebhookResponse generateWebhook(Map<String,String> body) {
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        HttpEntity<Map<String,String>> request = new HttpEntity<>(body, headers);
        ResponseEntity<GenerateWebhookResponse> resp = restTemplate.postForEntity(generateWebhookUrl, request, GenerateWebhookResponse.class);
        if (resp.getStatusCode().is2xxSuccessful()) {
            return resp.getBody();
        }
        return null;
    }

    public boolean submitFinalQuery(String webhookUrl, String accessToken, String finalQuery) {
        try {
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            headers.setBearerAuth(accessToken);
            String body = "{"finalQuery": " + org.springframework.util.StringUtils.quote(finalQuery) + "}";
            HttpEntity<String> req = new HttpEntity<>(body, headers);
            ResponseEntity<String> resp = restTemplate.postForEntity(webhookUrl, req, String.class);
            return resp.getStatusCode().is2xxSuccessful();
        } catch (Exception ex) {
            log.error("Error submitting finalQuery: {}", ex.getMessage(), ex);
            return false;
        }
    }
}
