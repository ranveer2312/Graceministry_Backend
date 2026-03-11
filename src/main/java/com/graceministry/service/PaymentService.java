package com.graceministry.service;

import java.time.LocalDateTime;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.graceministry.dto.PaymentRequest;
import com.graceministry.model.Payment;
import com.graceministry.repository.PaymentRepository;

@Service
public class PaymentService {

    @Autowired
    private PaymentRepository paymentRepository;

    @Autowired
    private EmailService emailService;

    public Payment savePayment(PaymentRequest request) {

        Payment payment = new Payment();

        payment.setOrderId(request.getOrderId());
        payment.setPaymentId(request.getPaymentId());
        payment.setName(request.getName());
        payment.setEmail(request.getEmail());
        payment.setAmount(request.getAmount());

        payment.setStatus("SUCCESS");

        payment.setReceiptNo("RCPT-" + System.currentTimeMillis());

        payment.setPaymentDate(LocalDateTime.now());

        paymentRepository.save(payment);

        emailService.sendReceipt(payment);

        return payment;
    }

    public void savePaymentInitial(Payment payment) {
        payment.setPaymentDate(LocalDateTime.now());
        paymentRepository.save(payment);
    }
}
