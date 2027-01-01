package org.example.simplelogin.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

import java.util.List;
import java.util.Map;

@Service
public class EmailService {

    @Value("${brevo.api.key}")
    private String apiKey;

    @Value("${brevo.sender}")
    private String sender;

    public void sendTempPassword(String to, String tempPassword) {
        RestClient.create().post()
                .uri("https://api.brevo.com/v3/smtp/email")
                .header("api-key", apiKey)
                .contentType(MediaType.APPLICATION_JSON)
                .body(Map.of(
                        "sender", Map.of("name", "Simple Login", "email", sender),
                        "to", List.of(Map.of("email", to)),
                        "subject", "Your temporary password",
                        "textContent", "Temporary password: " + tempPassword
                                + "\nIt expires in 15 minutes. Change it after you log in."
                                + "\nIf you did not ask for this, ignore this email."))
                .retrieve()
                .toBodilessEntity();
    }
}
