package com.alf.foodmanagement.service;

import com.alf.foodmanagement.dto.ResponseStructure;
import com.alf.foodmanagement.entity.Payment;
import com.alf.foodmanagement.entity.PaymentMethod;
import com.alf.foodmanagement.entity.PaymentStatus;
import com.alf.foodmanagement.exception.BadRequestException;
import com.alf.foodmanagement.exception.ResourceNotFoundException;
import com.alf.foodmanagement.repository.PaymentRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class PaymentService {

    @Autowired
    private PaymentRepository paymentRepository;

    // -----------------------------------------------------------------------
    // GET PAYMENT BY ID
    // -----------------------------------------------------------------------
    public ResponseEntity<ResponseStructure<Payment>> getPaymentById(Integer paymentId) {

        Payment payment = paymentRepository.findById(paymentId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Payment not found with ID: " + paymentId));

        ResponseStructure<Payment> response = new ResponseStructure<>();
        response.setStatusCode(HttpStatus.OK.value());
        response.setMessage("Payment fetched successfully");
        response.setData(payment);

        return new ResponseEntity<>(response, HttpStatus.OK);
    }

    // -----------------------------------------------------------------------
    // GET PAYMENTS BY STATUS
    // -----------------------------------------------------------------------
    public ResponseEntity<ResponseStructure<List<Payment>>> getPaymentByStatus(
            PaymentStatus paymentStatus) {

        List<Payment> payments = paymentRepository.findByPaymentStatus(paymentStatus);

        if (payments.isEmpty())
            throw new ResourceNotFoundException(
                    "No payments found with status: " + paymentStatus);

        ResponseStructure<List<Payment>> response = new ResponseStructure<>();
        response.setStatusCode(HttpStatus.OK.value());
        response.setMessage("Payments fetched successfully with status: " + paymentStatus);
        response.setData(payments);

        return new ResponseEntity<>(response, HttpStatus.OK);
    }

    // -----------------------------------------------------------------------
    // GET PAYMENTS BY PAYMENT METHOD
    // -----------------------------------------------------------------------
    public ResponseEntity<ResponseStructure<List<Payment>>> getPaymentByPaymentMethod(
            PaymentMethod paymentMethod) {

        List<Payment> payments = paymentRepository.findByPaymentMethod(paymentMethod);

        if (payments.isEmpty())
            throw new ResourceNotFoundException(
                    "No payments found with method: " + paymentMethod);

        ResponseStructure<List<Payment>> response = new ResponseStructure<>();
        response.setStatusCode(HttpStatus.OK.value());
        response.setMessage("Payments fetched successfully with method: " + paymentMethod);
        response.setData(payments);

        return new ResponseEntity<>(response, HttpStatus.OK);
    }

    // -----------------------------------------------------------------------
    // UPDATE PAYMENT STATUS
    // Business Logic:
    //   1. Validate payment exists
    //   2. Only PENDING payments can be updated
    //   3. PENDING can move to SUCCESS or FAILED only
    //   4. SUCCESS and FAILED are final — cannot be changed
    // -----------------------------------------------------------------------
    public ResponseEntity<ResponseStructure<Payment>> updatePaymentStatus(
            Integer paymentId, PaymentStatus newStatus) {

        // 1. Validate payment exists
        Payment payment = paymentRepository.findById(paymentId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Payment not found with ID: " + paymentId));

        // 2. Only PENDING payments can be updated
        if (payment.getPaymentStatus() == PaymentStatus.SUCCESS)
            throw new BadRequestException(
                    "Payment is already SUCCESS and cannot be updated.");

        if (payment.getPaymentStatus() == PaymentStatus.FAILED)
            throw new BadRequestException(
                    "Payment is already FAILED and cannot be updated.");

        // 3. New status must be SUCCESS or FAILED
        if (newStatus == PaymentStatus.PENDING)
            throw new BadRequestException(
                    "Cannot update payment status back to PENDING.");

        payment.setPaymentStatus(newStatus);
        paymentRepository.save(payment);

        ResponseStructure<Payment> response = new ResponseStructure<>();
        response.setStatusCode(HttpStatus.OK.value());
        response.setMessage("Payment status updated to " + newStatus + " successfully.");
        response.setData(payment);

        return new ResponseEntity<>(response, HttpStatus.OK);
    }
}