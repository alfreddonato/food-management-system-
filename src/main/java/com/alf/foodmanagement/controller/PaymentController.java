package com.alf.foodmanagement.controller;

import com.alf.foodmanagement.dto.ResponseStructure;
import com.alf.foodmanagement.entity.Payment;
import com.alf.foodmanagement.entity.PaymentMethod;
import com.alf.foodmanagement.entity.PaymentStatus;
import com.alf.foodmanagement.service.PaymentService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/payments")
public class PaymentController {

    @Autowired
    private PaymentService paymentService;

    // GET /payments/{paymentId}
    @GetMapping("/{paymentId}")
    public ResponseEntity<ResponseStructure<Payment>> getPaymentById(
            @PathVariable Integer paymentId) {
        return paymentService.getPaymentById(paymentId);
    }

    // GET /payments/status/{paymentStatus}
    @GetMapping("/status/{paymentStatus}")
    public ResponseEntity<ResponseStructure<List<Payment>>> getPaymentByStatus(
            @PathVariable PaymentStatus paymentStatus) {
        return paymentService.getPaymentByStatus(paymentStatus);
    }

    // GET /payments/method/{paymentMethod}
    @GetMapping("/method/{paymentMethod}")
    public ResponseEntity<ResponseStructure<List<Payment>>> getPaymentByPaymentMethod(
            @PathVariable PaymentMethod paymentMethod) {
        return paymentService.getPaymentByPaymentMethod(paymentMethod);
    }

    // PUT /payments/update-status/{paymentId}?newStatus=SUCCESS
    @PutMapping("/update-status/{paymentId}")
    public ResponseEntity<ResponseStructure<Payment>> updatePaymentStatus(
            @PathVariable Integer paymentId,
            @RequestParam PaymentStatus newStatus) {
        return paymentService.updatePaymentStatus(paymentId, newStatus);
    }
}