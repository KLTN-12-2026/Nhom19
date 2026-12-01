package com.example.device_maintenance_backend.service;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.client.JdkClientHttpRequestFactory;
import org.springframework.stereotype.Component;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestClientResponseException;
import org.springframework.web.server.ResponseStatusException;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.net.http.HttpClient;
import java.time.Duration;
import java.time.Instant;
import java.util.Base64;
import java.util.Map;

@Component
public class GmailApiMailSender {
    private static final Logger log=LoggerFactory.getLogger(GmailApiMailSender.class);
    private final String clientId;
    private final String clientSecret;
    private final String refreshToken;
    private final RestClient client;
    private String accessToken;
    private Instant refreshAt=Instant.EPOCH;

    public GmailApiMailSender(@Value("${app.mail.gmail.client-id:}") String clientId,
            @Value("${app.mail.gmail.client-secret:}") String clientSecret,
            @Value("${app.mail.gmail.refresh-token:}") String refreshToken) {
        this.clientId=clientId.strip();
        this.clientSecret=clientSecret.strip();
        this.refreshToken=refreshToken.strip();
        var http=HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(3)).build();
        var requests=new JdkClientHttpRequestFactory(http);
        requests.setReadTimeout(Duration.ofSeconds(5));
        this.client=RestClient.builder().requestFactory(requests).build();
    }

    public void send(MimeMessage message) {
        String stage="oauth-refresh";
        try {
            String token=token();
            stage="messages.send";
            message.saveChanges();
            var output=new ByteArrayOutputStream();
            message.writeTo(output);
            String raw=Base64.getUrlEncoder().withoutPadding().encodeToString(output.toByteArray());
            client.post().uri("https://gmail.googleapis.com/gmail/v1/users/me/messages/send")
                    .headers(headers -> headers.setBearerAuth(token))
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(Map.of("raw",raw)).retrieve().toBodilessEntity();
        } catch (RestClientResponseException failure) {
            if (failure.getStatusCode().value()==401) clearToken();
            // Never log response bodies, message content, recipient addresses or OAuth tokens.
            log.warn("Gmail API email failed: stage={}, HTTP {}. Check OAuth credentials, "
                            + "gmail.send scope, Gmail API enablement and sending limits.",
                    stage,failure.getStatusCode().value());
            throw unavailable();
        } catch (RestClientException | MessagingException | IOException failure) {
            log.warn("Gmail API email failed: stage={}, exceptionType={}",
                    stage,failure.getClass().getSimpleName());
            throw unavailable();
        }
    }

    private synchronized String token() {
        if (accessToken!=null && Instant.now().isBefore(refreshAt)) return accessToken;
        if (clientId.isBlank() || clientSecret.isBlank() || refreshToken.isBlank()) {
            log.warn("Gmail API email unavailable: configure GMAIL_CLIENT_ID, GMAIL_CLIENT_SECRET and GMAIL_REFRESH_TOKEN");
            throw unavailable();
        }
        var form=new LinkedMultiValueMap<String,String>();
        form.add("client_id",clientId);
        form.add("client_secret",clientSecret);
        form.add("refresh_token",refreshToken);
        form.add("grant_type","refresh_token");
        var response=client.post().uri("https://oauth2.googleapis.com/token")
                .contentType(MediaType.APPLICATION_FORM_URLENCODED)
                .body(form).retrieve().body(TokenResponse.class);
        if (response==null || response.accessToken()==null || response.accessToken().isBlank()
                || response.expiresIn()<=0) {
            log.warn("Gmail API token endpoint returned an incomplete response");
            throw unavailable();
        }
        accessToken=response.accessToken();
        refreshAt=Instant.now().plusSeconds(Math.max(0,response.expiresIn()-60));
        return accessToken;
    }

    private synchronized void clearToken() {
        accessToken=null;
        refreshAt=Instant.EPOCH;
    }

    @JsonIgnoreProperties(ignoreUnknown=true)
    private record TokenResponse(@JsonProperty("access_token") String accessToken,
                                 @JsonProperty("expires_in") long expiresIn) {
        @Override public String toString() { return "GmailTokenResponse[redacted]"; }
    }

    private ResponseStatusException unavailable() {
        return new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE,
                "Unable to send recovery email. Please try again later");
    }
}
