package com.alf.foodmanagement.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.alf.foodmanagement.entity.Payment;
import com.alf.foodmanagement.entity.PaymentMethod;
import com.alf.foodmanagement.entity.PaymentStatus;

public interface PaymentRepository extends JpaRepository<Payment, Integer>
{
	  List<Payment> findByPaymentStatus(PaymentStatus paymentStatus);

	  List<Payment> findByPaymentMethod(PaymentMethod paymentMethod);
}
