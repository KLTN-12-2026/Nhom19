package com.example.device_maintenance_backend.service;

import jakarta.mail.MessagingException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.mail.MailException;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;
import org.thymeleaf.context.Context;
import org.thymeleaf.spring6.SpringTemplateEngine;
import java.time.Year;
import java.time.ZoneId;

@Service
public class PasswordResetMailService {
    private final JavaMailSender sender;
    private final SpringTemplateEngine templates;
    private final String from;

    public PasswordResetMailService(JavaMailSender sender, SpringTemplateEngine templates,
            @Value("${spring.mail.username}") String from) {
        this.sender=sender;
        this.templates=templates;
        this.from=from;
    }

    public void sendOtp(String recipient, String fullName, String otp) {
        if (from==null || from.isBlank()) {
            throw unavailable();
        }
        Context context=new Context();
        context.setVariable("otp",otp);
        context.setVariable("otpDigits",otp.split(""));
        context.setVariable("fullName",fullName==null || fullName.isBlank() ? "bạn" : fullName.strip());
        context.setVariable("year",Year.now(ZoneId.of("Asia/Ho_Chi_Minh")).getValue());
        try {
            var message=sender.createMimeMessage();
            var helper=new MimeMessageHelper(message,"UTF-8");
            helper.setFrom(from);
            helper.setTo(recipient);
            helper.setSubject("DeviceCare AI - Mã OTP đặt lại mật khẩu");
            helper.setText(templates.process("mail/password-reset-otp",context),true);
            sender.send(message);
        } catch (MailException | MessagingException failure) {
            // Never expose SMTP credentials or the OTP in the API error.
            throw unavailable();
        }
    }

    private ResponseStatusException unavailable() {
        return new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE,
                "Unable to send recovery email. Please try again later");
    }
}
