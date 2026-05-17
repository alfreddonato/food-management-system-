package com.alf.foodmanagement.controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.alf.foodmanagement.dto.ResponseStructure;
import com.alf.foodmanagement.entity.Customer;
import com.alf.foodmanagement.service.CustomerService;

@RestController
@RequestMapping("/customer")
public class CustomerController {
		
	@Autowired
	CustomerService customerService;
	@PostMapping
	public ResponseEntity<ResponseStructure<Customer>> createCustomer(@RequestBody Customer customer){
		return customerService.createCustomer(customer);
	}
	
	@GetMapping
	public ResponseEntity<ResponseStructure<List<Customer>>> fetchAllCustomer(){
		return customerService.fetchAllCustomer();
	}
	
	@GetMapping("/{customerId}")
	public ResponseEntity<ResponseStructure<Customer>> fetchCustomerById(@PathVariable Integer customerId){
		return customerService.fecthCustomerById(customerId);
	}
	@PutMapping("/{customerId}")
	public ResponseEntity<ResponseStructure<Customer>> updateCustomer(@PathVariable Integer customerId,@RequestBody Customer customer){
		return customerService.updateCustomer(customerId, customer);
	}
	@DeleteMapping("/{id}")
	public ResponseEntity<ResponseStructure<String>> deleteCustomer(@PathVariable int id) {
	    return customerService.deleteCustomer(id);
	}
	@GetMapping("/contact/{contactNumber}")
	public ResponseEntity<ResponseStructure<Customer>> getCustomerByContactNo(@PathVariable Long contactNumber){
		return customerService.getCustomerByContact(contactNumber);
	}
}
