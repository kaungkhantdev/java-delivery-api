package com.delivery.api.infrastructure.mail;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;

@Slf4j
@Service
@RequiredArgsConstructor
public class MailService {

    private final JavaMailSender mailSender;

    public void sendOrderConfirmation(String to, String name, String orderId, BigDecimal total) {
        try {
            SimpleMailMessage msg = new SimpleMailMessage();
            msg.setTo(to);
            msg.setSubject("Order Confirmed - #" + orderId);
            msg.setText("""
                    Hi %s,
                    
                    Your order has been placed!
                    
                    Order ID: %s
                    Total: ฿%s (includes delivery fee)
                    
                    You can track your delivery in the app.
                    
                    Bon appétit!
                    """.formatted(name, orderId, total.toPlainString()));
            mailSender.send(msg);
        } catch (Exception ex) {
            log.error("Failed to send order confirmation to {}", to, ex);
        }
    }
}
