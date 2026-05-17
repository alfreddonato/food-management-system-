package com.alf.foodmanagement.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.alf.foodmanagement.entity.Customer;

public interface CustomerRepository extends JpaRepository<Customer,Integer>
{

	boolean existsByEmail(String email);

	boolean existsByContact(Long contact);

	Optional<Customer> findByEmail(String email);

	Optional<Customer> findByContact(Long contact);
}
