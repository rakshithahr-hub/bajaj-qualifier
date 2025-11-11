package com.example.bajaj_qualifier;

import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.http.*;
import org.springframework.web.client.RestTemplate;

import java.util.HashMap;
import java.util.Map;

@SpringBootApplication
public class BajajQualifierApplication implements CommandLineRunner {

    public static void main(String[] args) {
        SpringApplication.run(BajajQualifierApplication.class, args);
    }

    @Override
    public void run(String... args) throws Exception {

        // ✅ Create RestTemplate here instead of autowiring it
        RestTemplate restTemplate = new RestTemplate();

        // Step 1: Generate webhook and token
        String webhookUrl = "https://bfhldevapigw.healthrx.co.in/hiring/generateWebhook/JAVA";

        Map<String, String> requestBody = new HashMap<>();
        requestBody.put("name", "Rakshitha H R");
        requestBody.put("regNo", "U25UV22T006034");
        requestBody.put("email", "raraviravi258@gmail.com");

        System.out.println("🔹 Sending webhook generation request...");

        ResponseEntity<Map> response = restTemplate.postForEntity(webhookUrl, requestBody, Map.class);

        if (response.getStatusCode() == HttpStatus.OK && response.getBody() != null) {
            Map<String, Object> responseBody = response.getBody();
            String webhook = (String) responseBody.get("webhook");
            String token = (String) responseBody.get("accessToken");

            System.out.println("✅ Webhook URL: " + webhook);
            System.out.println("✅ Access Token: " + token);

            // Step 2: Replace this with your real SQL query
            String finalSqlQuery = "SELECT \r\n"
            		+ "    e.EMP_ID,\r\n"
            		+ "    e.FIRST_NAME,\r\n"
            		+ "    e.LAST_NAME,\r\n"
            		+ "    d.DEPARTMENT_NAME,\r\n"
            		+ "    COUNT(y.EMP_ID) AS YOUNGER_EMPLOYEES_COUNT\r\n"
            		+ "FROM \r\n"
            		+ "    EMPLOYEE e\r\n"
            		+ "JOIN \r\n"
            		+ "    DEPARTMENT d ON e.DEPARTMENT_ID = d.DEPARTMENT_ID\r\n"
            		+ "LEFT JOIN \r\n"
            		+ "    EMPLOYEE y ON y.DEPARTMENT_ID = e.DEPARTMENT_ID\r\n"
            		+ "                 AND y.AGE < e.AGE\r\n"
            		+ "GROUP BY \r\n"
            		+ "    e.EMP_ID, e.FIRST_NAME, e.LAST_NAME, d.DEPARTMENT_NAME\r\n"
            		+ "ORDER BY \r\n"
            		+ "    e.EMP_ID DESC;\r\n"
            		+ "";

            // Step 3: Prepare headers and body for submission
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            headers.set("Authorization", token); // or "Bearer " + token if needed

            Map<String, String> finalBody = new HashMap<>();
            finalBody.put("finalQuery", finalSqlQuery);

            HttpEntity<Map<String, String>> entity = new HttpEntity<>(finalBody, headers);

            // Step 4: Submit SQL query
            System.out.println("🚀 Submitting final SQL query...");
            ResponseEntity<String> submitResponse =
                    restTemplate.postForEntity(webhook, entity, String.class);

            System.out.println("🟢 Submission Response: " + submitResponse.getStatusCode());
            System.out.println("🟢 Response Body: " + submitResponse.getBody());
        } else {
            System.out.println("❌ Failed to generate webhook. Check your details or internet connection.");
        }
    }
}
