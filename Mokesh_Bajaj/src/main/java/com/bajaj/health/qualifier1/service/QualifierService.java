package com.bajaj.health.qualifier1.service;

import com.bajaj.health.qualifier1.dto.SolutionRequest;
import com.bajaj.health.qualifier1.dto.WebhookRequest;
import com.bajaj.health.qualifier1.dto.WebhookResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

@Service
@RequiredArgsConstructor
@Slf4j
public class QualifierService implements ApplicationRunner {

    private final RestTemplate restTemplate;

    private static final String GENERATE_WEBHOOK_URL = "https://bfhldevapigw.healthrx.co.in/hiring/generateWebhook/JAVA";

    @Override
    public void run(ApplicationArguments args) throws Exception {
        log.info("Starting Qualifier 1 Task...");
        executeTask();
    }

    public void executeTask() {
        try {
            // Step 1: Generate Webhook
            WebhookResponse webhookResponse = generateWebhook();
            if (webhookResponse == null) {
                log.error("Failed to generate webhook. Exiting.");
                return;
            }
            log.info("Webhook generated successfully. URL: {}, Token: {}", webhookResponse.getWebhookUrl(), webhookResponse.getAccessToken());

            // Step 2: Solve Problem (Placeholder)
            String sqlSolution = solveProblem();
            log.info("SQL Solution prepared: {}", sqlSolution);

            // Step 3: Submit Solution
            submitSolution(webhookResponse.getWebhookUrl(), webhookResponse.getAccessToken(), sqlSolution);

        } catch (Exception e) {
            log.error("An error occurred during task execution", e);
        }
    }

    private WebhookResponse generateWebhook() {
        log.info("Sending request to generate webhook...");
        WebhookRequest request = new WebhookRequest("Mokesh Bajaj", "REG12347", "mokesh@example.com"); // TODO: Update with actual details if needed
        // Note: User provided "REG12347" in the prompt example, but their own regNo might be different. 
        // The prompt says "My question is odd", REG12347 ends in 47 (odd).
        // I will use the values from the prompt example for now, user can change them.
        
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);

        HttpEntity<WebhookRequest> entity = new HttpEntity<>(request, headers);

        try {
            ResponseEntity<WebhookResponse> response = restTemplate.postForEntity(GENERATE_WEBHOOK_URL, entity, WebhookResponse.class);
            return response.getBody();
        } catch (Exception e) {
            log.error("Error generating webhook: {}", e.getMessage());
            throw e;
        }
    }

    private String solveProblem() {
        return "SELECT " +
                "d.DEPARTMENT_NAME, " +
                "t.SALARY, " +
                "t.EMPLOYEE_NAME, " +
                "t.AGE " +
                "FROM ( " +
                "SELECT " +
                "e.DEPARTMENT, " +
                "SUM(p.AMOUNT) as SALARY, " +
                "CONCAT(e.FIRST_NAME, ' ', e.LAST_NAME) as EMPLOYEE_NAME, " +
                "TIMESTAMPDIFF(YEAR, e.DOB, CURDATE()) as AGE, " +
                "RANK() OVER (PARTITION BY e.DEPARTMENT ORDER BY SUM(p.AMOUNT) DESC) as rnk " +
                "FROM " +
                "EMPLOYEE e " +
                "JOIN " +
                "PAYMENTS p ON e.EMP_ID = p.EMP_ID " +
                "WHERE " +
                "DAY(p.PAYMENT_TIME) <> 1 " +
                "GROUP BY " +
                "e.EMP_ID, e.DEPARTMENT, e.FIRST_NAME, e.LAST_NAME, e.DOB " +
                ") t " +
                "JOIN " +
                "DEPARTMENT d ON t.DEPARTMENT = d.DEPARTMENT_ID " +
                "WHERE " +
                "t.rnk = 1";
    }

    private void submitSolution(String webhookUrl, String accessToken, String solution) {
        log.info("Submitting solution to {}", webhookUrl);
        
        SolutionRequest request = new SolutionRequest(solution);

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.set("Authorization", accessToken);

        HttpEntity<SolutionRequest> entity = new HttpEntity<>(request, headers);

        try {
            ResponseEntity<String> response = restTemplate.postForEntity(webhookUrl, entity, String.class);
            log.info("Solution submitted. Response: {}", response.getBody());
        } catch (Exception e) {
            log.error("Error submitting solution: {}", e.getMessage());
            throw e;
        }
    }
}
