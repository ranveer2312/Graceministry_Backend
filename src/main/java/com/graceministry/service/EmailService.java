package com.graceministry.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Service;

import com.graceministry.model.Payment;

import jakarta.mail.internet.MimeMessage;

@Service
public class EmailService {

    @Autowired
    private JavaMailSender mailSender;

    @Autowired
    private PdfService pdfService;

    public void sendReceipt(Payment payment) {
        try {
            MimeMessage message = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(message, true);

            helper.setTo(payment.getEmail());
            helper.setSubject("Payment Receipt - Grace Ministry");

            String emailBody = "Dear " + payment.getName() + ",\n\n" +
                    "Thank you for your generous donation to Grace Ministry.\n\n" +
                    "Payment Details:\n" +
                    "Amount: ₹" + payment.getAmount() + "\n" +
                    "Receipt No: " + payment.getReceiptNo() + "\n" +
                    "Payment ID: " + payment.getPaymentId() + "\n\n" +
                    "Please find your receipt attached.\n\n" +
                    "God bless you!\n" +
                    "Grace Ministry Team";

            helper.setText(emailBody);

            byte[] pdfBytes = pdfService.generateReceipt(payment);
            helper.addAttachment("Receipt_" + payment.getReceiptNo() + ".pdf", 
                    new ByteArrayResource(pdfBytes));

            mailSender.send(message);
            System.out.println("Receipt email sent to: " + payment.getEmail());
        } catch (Exception e) {
            System.out.println("Email sending failed: " + e.getMessage());
            e.printStackTrace();
        }
    }
}
