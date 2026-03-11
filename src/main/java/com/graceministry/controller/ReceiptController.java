package com.graceministry.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.graceministry.model.Payment;
import com.graceministry.repository.PaymentRepository;
import com.graceministry.service.PdfService;

@RestController
@RequestMapping("/api/receipt")
public class ReceiptController {

    @Autowired
    private PdfService pdfService;

    @Autowired
    private PaymentRepository paymentRepository;

    @GetMapping("/{paymentId}")
    public ResponseEntity<byte[]> downloadReceipt(@PathVariable String paymentId) throws Exception {
        Payment payment = paymentRepository.findByPaymentId(paymentId);
        
        if (payment == null) {
            return ResponseEntity.notFound().build();
        }

        byte[] pdf = pdfService.generateReceipt(payment);

        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=Receipt_" + payment.getReceiptNo() + ".pdf")
                .contentType(MediaType.APPLICATION_PDF)
                .body(pdf);
    }
}
