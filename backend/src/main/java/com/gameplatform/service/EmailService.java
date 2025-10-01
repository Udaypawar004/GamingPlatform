package com.gameplatform.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

@Service
public class EmailService {
    
    @Autowired
    private JavaMailSender mailSender;
    
    @Value("${mail.from}")
    private String fromEmail;
    
    public void sendOtpEmail(String email, String name, String otp) {
        try {
            SimpleMailMessage message = new SimpleMailMessage();
            message.setFrom(fromEmail);
            message.setTo(email);
            message.setSubject("Your OTP for Gaming Platform");
            message.setText(String.format("Dear %s,\n\nYour verification code for Gaming Platform is: %s\n\nThis code will expire in 5 minutes for security purposes.\n\nIf you didn't request this code, please ignore this email.\n\nBest regards,\nGaming Platform Team", name, otp));
            
            mailSender.send(message);
        } catch (Exception e) {
            System.err.println("Email sending failed: " + e.getMessage());
            // Don't throw exception, just log it
        }
    }
}