package in.sj.secureauth.service;

import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

@Service
public class EmailService {

    private final RestClient restClient;

    private final String apiUrl;
    private final String apiKey;
    private final String senderEmail;
    private final String senderName;

    public EmailService(
            @Value("${brevo.api.url}") String apiUrl,
            @Value("${brevo.api.key}") String apiKey,
            @Value("${app.email.sender}") String senderEmail,
            @Value("${app.email.sender-name}") String senderName) {

        // Create RestClient directly instead of injecting its Builder.
        this.restClient = RestClient.create();

        this.apiUrl = apiUrl;
        this.apiKey = apiKey;
        this.senderEmail = senderEmail;
        this.senderName = senderName;
    }

    public void sendVerificationEmail(
            String recipientEmail,
            String verificationLink) {

        String htmlContent = """
                <!DOCTYPE html>
                <html>
                <body style="font-family: Arial, sans-serif;
                             background-color: #f4f4f4;
                             padding: 30px;">

                    <div style="max-width: 600px;
                                margin: auto;
                                background: white;
                                padding: 30px;
                                border-radius: 10px;">

                        <h2 style="color: #2563eb;">
                            Welcome to SecureAuth!
                        </h2>

                        <p>Thank you for registering.</p>

                        <p>
                            Please verify your email address
                            by clicking the button below.
                        </p>

                        <a href="%s"
                           style="display: inline-block;
                                  background: #2563eb;
                                  color: white;
                                  padding: 12px 24px;
                                  text-decoration: none;
                                  border-radius: 6px;">
                            Verify Email
                        </a>

                        <p style="margin-top: 25px;">
                            This verification link expires in 24 hours.
                        </p>

                        <p>
                            If you did not create this account,
                            please ignore this email.
                        </p>

                        <p>Regards,<br>SecureAuth Team</p>

                    </div>

                </body>
                </html>
                """.formatted(verificationLink);

        Map<String, Object> requestBody = Map.of(
                "sender", Map.of(
                        "name", senderName,
                        "email", senderEmail
                ),
                "to", List.of(
                        Map.of("email", recipientEmail)
                ),
                "subject", "Verify Your SecureAuth Account",
                "htmlContent", htmlContent
        );

        restClient.post()
                .uri(apiUrl)
                .header("api-key", apiKey)
                .contentType(MediaType.APPLICATION_JSON)
                .body(requestBody)
                .retrieve()
                .toBodilessEntity();
    }
    
    public void sendPasswordResetEmail(
            String recipientEmail,
            String resetLink) {

        String htmlContent = """
                <!DOCTYPE html>
                <html>
                <body style="font-family: Arial, sans-serif;
                             background-color: #f4f4f4;
                             padding: 30px;">

                    <div style="max-width: 600px;
                                margin: auto;
                                background: white;
                                padding: 30px;
                                border-radius: 10px;">

                        <h2 style="color: #2563eb;">
                            Password Reset Request
                        </h2>

                        <p>We received a request to reset your SecureAuth account password.</p>

                        <p>Click the button below to reset your password.</p>

                        <a href="%s"
                           style="display: inline-block;
                                  background: #2563eb;
                                  color: white;
                                  padding: 12px 24px;
                                  text-decoration: none;
                                  border-radius: 6px;">

                            Reset Password

                        </a>

                        <p style="margin-top: 25px;">
                            This password reset link expires in 15 minutes.
                        </p>

                        <p>
                            If you did not request a password reset,
                            please ignore this email.
                        </p>

                        <p>
                            Regards,<br>
                            SecureAuth Team
                        </p>

                    </div>

                </body>
                </html>
                """.formatted(resetLink);

        Map<String, Object> requestBody = Map.of(
                "sender", Map.of(
                        "name", senderName,
                        "email", senderEmail
                ),
                "to", List.of(
                        Map.of("email", recipientEmail)
                ),
                "subject", "Reset Your SecureAuth Password",
                "htmlContent", htmlContent
        );

        restClient.post()
                .uri(apiUrl)
                .header("api-key", apiKey)
                .contentType(MediaType.APPLICATION_JSON)
                .body(requestBody)
                .retrieve()
                .toBodilessEntity();
    }
    
}