package com.example.device_maintenance_backend.service;

import jakarta.mail.MessagingException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.mail.MailException;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.http.MediaType;
import org.springframework.http.client.JdkClientHttpRequestFactory;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestClientResponseException;
import org.springframework.web.server.ResponseStatusException;
import org.thymeleaf.context.Context;
import org.thymeleaf.spring6.SpringTemplateEngine;
import java.time.Year;
import java.time.ZoneId;
import java.time.Duration;
import java.net.http.HttpClient;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@Service
public class PasswordResetMailService {
    private static final Logger log=LoggerFactory.getLogger(PasswordResetMailService.class);
    private final JavaMailSender sender;
    private final SpringTemplateEngine templates;
    private final String from;
    private final String provider;
    private final String resendApiKey;
    private final RestClient resend;
    private final GmailApiMailSender gmail;

    public PasswordResetMailService(JavaMailSender sender, SpringTemplateEngine templates,
            @Value("${app.mail.from}") String from,
            @Value("${app.mail.provider:smtp}") String provider,
            @Value("${app.mail.resend-api-key:}") String resendApiKey,
            GmailApiMailSender gmail) {
        this.sender=sender;
        this.templates=templates;
        this.from=from.strip();
        this.provider=provider.strip().toLowerCase(Locale.ROOT);
        this.resendApiKey=resendApiKey.strip();
        this.gmail=gmail;
        var http=HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(3)).build();
        var requests=new JdkClientHttpRequestFactory(http);
        requests.setReadTimeout(Duration.ofSeconds(10));
        this.resend=RestClient.builder().baseUrl("https://api.resend.com")
                .requestFactory(requests).build();
    }

    public void sendOtp(String recipient, String fullName, String otp) {
        if (from.isBlank()) {
            log.warn("OTP email delivery is unavailable: configure MAIL_FROM (or MAIL_USERNAME for SMTP)");
            throw unavailable();
        }
        if (!provider.equals("smtp") && !provider.equals("resend") && !provider.equals("gmail-api")) {
            log.warn("OTP email delivery is unavailable: MAIL_PROVIDER must be smtp, resend or gmail-api");
            throw unavailable();
        }
        if (provider.equals("resend") && resendApiKey.isBlank()) {
            log.warn("OTP email delivery is unavailable: RESEND_API_KEY is empty");
            throw unavailable();
        }
        Context context=new Context();
        context.setVariable("otp",otp);
        context.setVariable("otpDigits",otp.split(""));
        context.setVariable("fullName",fullName==null || fullName.isBlank() ? "bạn" : fullName.strip());
        context.setVariable("year",Year.now(ZoneId.of("Asia/Ho_Chi_Minh")).getValue());
        String html=templates.process("mail/password-reset-otp",context);
        String subject="DeviceCare AI - Mã OTP đặt lại mật khẩu";
        if (provider.equals("resend")) {
            sendWithResend(recipient,subject,html);
            return;
        }
        try {
            var message=sender.createMimeMessage();
            var helper=new MimeMessageHelper(message,"UTF-8");
            helper.setFrom(from);
            helper.setTo(recipient);
            helper.setSubject(subject);
            helper.setText(html,true);
            if (provider.equals("gmail-api")) gmail.send(message);
            else sender.send(message);
        } catch (MailException | MessagingException failure) {
            Throwable root=failure;
            while (root.getCause()!=null && root.getCause()!=root) root=root.getCause();
            log.warn("OTP email delivery failed: exceptionType={}, rootCauseType={}. "
                            + "Check mail credentials and outbound SMTP access on the hosting plan.",
                    failure.getClass().getSimpleName(),root.getClass().getSimpleName());
            // Never expose SMTP credentials or the OTP in the API error.
            throw unavailable();
        }
    }

    private void sendWithResend(String recipient, String subject, String html) {
        try {
            resend.post().uri("/emails")
                    .headers(headers -> headers.setBearerAuth(resendApiKey))
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(Map.of("from",from,"to",List.of(recipient),"subject",subject,"html",html))
                    .retrieve().toBodilessEntity();
        } catch (RestClientResponseException failure) {
            // Response bodies may contain recipient addresses or message contents; log only status.
            log.warn("OTP email delivery via Resend failed: HTTP {}. "
                            + "Check the API key, verified sender domain, recipient restrictions and quota.",
                    failure.getStatusCode().value());
            throw unavailable();
        } catch (RestClientException failure) {
            log.warn("OTP email delivery via Resend failed: exceptionType={}",
                    failure.getClass().getSimpleName());
            throw unavailable();
        }
    }

    private ResponseStatusException unavailable() {
        return new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE,
                "Unable to send recovery email. Please try again later");
    }
}
