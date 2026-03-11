package com.graceministry.controller;

import org.json.JSONObject;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.graceministry.dto.PaymentRequest;
import com.graceministry.model.Payment;
import com.graceministry.service.PaymentService;
import com.graceministry.service.RazorpayService;
import com.razorpay.Order;

@RestController
@RequestMapping("/api/payment")
public class PaymentController {

    @Autowired
    private RazorpayService razorpayService;

    @Autowired
    private PaymentService paymentService;

    @PostMapping("/create-order")
    public ResponseEntity<?> createOrder(@RequestParam long amount, @RequestParam String name, @RequestParam String email, @RequestParam(required = false) String phone) throws Exception {

        System.out.println("Received amount: " + amount);
        Order order = razorpayService.createOrder(amount);
        
        JSONObject orderJson = new JSONObject(order.toString());
        String orderId = orderJson.getString("id");
        int orderAmount = orderJson.getInt("amount");
        String currency = orderJson.getString("currency");
        System.out.println("Order created - ID: " + orderId + ", Amount: " + orderAmount);
        
        Payment payment = new Payment();
        payment.setOrderId(orderId);
        payment.setName(name);
        payment.setEmail(email);
        payment.setAmount(amount);
        payment.setStatus("PENDING");
        
        try {
            paymentService.savePaymentInitial(payment);
            System.out.println("Payment saved: " + orderId);
        } catch (Exception e) {
            System.out.println("Error saving payment: " + e.getMessage());
            e.printStackTrace();
        }

        return ResponseEntity.ok(orderJson.toMap());
    }

    @PostMapping(value = "/verify", consumes = "application/json")
    public ResponseEntity<?> verifyPayment(@RequestBody PaymentRequest request) {

        Payment payment = paymentService.savePayment(request);

        return ResponseEntity.ok(payment);
    }
}
