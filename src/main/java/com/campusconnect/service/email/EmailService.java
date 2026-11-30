package com.campusconnect.service.email;

import java.io.UnsupportedEncodingException;

import jakarta.mail.internet.InternetAddress;
import jakarta.mail.internet.MimeMessage;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.MailException;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import jakarta.mail.MessagingException;

@Service
public class EmailService {

    private final JavaMailSender mailSender;
    private final String fromEmail;

    public EmailService(
            JavaMailSender mailSender,
            @Value("${app.mail.from}") String fromEmail) {
        this.mailSender = mailSender;
        this.fromEmail = fromEmail;
    }

    public void sendInviteEmail(String toEmail, String fullName, String inviteLink) {
        String subject = "CampusConnect - Complete Your Student Registration";
        String html = """
                <p>Hi %s,</p>
                <p>You have been invited to register on <b>CampusConnect</b>.</p>
                <p>Follow these steps to complete your registration:</p>
                <ol>
                    <li>Click your one-time invite link below.</li>
                    <li>Verify your email using the 6-digit OTP sent to this address.</li>
                    <li>Set your password and complete your student profile.</li>
                </ol>
                <p><a href="%s">Complete Registration</a></p>
                <p>This link expires in 48 hours and can only be used once.</p>
                """.formatted(fullName, inviteLink);

        sendHtmlEmail(toEmail, subject, html);
    }

    @Async
    public void sendOtpEmail(String toEmail, String otp) {
        String subject = "CampusConnect - Your Verification OTP";
        String html = """
                <p>Your one-time verification code is:</p>
                <h2>%s</h2>
                <p>This OTP is valid for 10 minutes. Do not share it with anyone.</p>
                """.formatted(otp);

        sendHtmlEmail(toEmail, subject, html);
    }

    private void sendHtmlEmail(String to, String subject, String htmlBody) {
        try {
            MimeMessage message = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(message, true, "UTF-8");
            helper.setFrom(new InternetAddress(fromEmail, "CampusConnect"));
            helper.setTo(to);
            helper.setSubject(subject);
            helper.setText(htmlBody, true);
            mailSender.send(message);
        } catch (MessagingException | UnsupportedEncodingException | MailException e) {
            throw new EmailDeliveryException("Email delivery failed", e);
        }
    }
}