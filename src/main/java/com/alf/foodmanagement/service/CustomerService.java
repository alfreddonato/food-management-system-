package com.alf.foodmanagement.service;

import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

import com.alf.foodmanagement.dto.ResponseStructure;
import com.alf.foodmanagement.entity.Customer;
import com.alf.foodmanagement.exception.NoRecordFoundException;
import com.alf.foodmanagement.exception.ResourceNotFoundException;
import com.alf.foodmanagement.repository.CustomerRepository;

@Service
public class CustomerService {
	@Autowired
	CustomerRepository customerRepository;
	
	//create customer
	 public ResponseEntity<ResponseStructure<Customer>> createCustomer(Customer customer) {

	        // Validate contact length = 10
	        if (customer.getContact() == null || String.valueOf(customer.getContact()).length() != 10) {
	            throw new DataIntegrityViolationException("Contact number must be exactly 10 digits");
	        }
	        // Check email uniqueness
	        if (customerRepository.existsByEmail(customer.getEmail())) {
	            throw new DataIntegrityViolationException("Email already exists");
	        }

	        // Check contact uniqueness
	        if (customerRepository.existsByContact(customer.getContact())) {
	            throw new DataIntegrityViolationException("Contact already exists");
	        }

	        

	        // Response structure
	        ResponseStructure<Customer> structure = new ResponseStructure<>();
	        structure.setStatusCode(HttpStatus.CREATED.value());
	        structure.setMessage("Customer created successfully");
	        structure.setData( customerRepository.save(customer));

	        return new ResponseEntity<>(structure, HttpStatus.CREATED);
	    }
	 //get All the customer
	 public ResponseEntity<ResponseStructure<List<Customer>>> fetchAllCustomer() {

		    List<Customer> customers = customerRepository.findAll();

		    if (customers.isEmpty()) {
		        throw new NoRecordFoundException("No customers found in the database");
		    }

		    ResponseStructure<List<Customer>> structure = new ResponseStructure<>();
		    structure.setStatusCode(HttpStatus.OK.value());
		    structure.setMessage("Customers fetched successfully");
		    structure.setData(customers);

		    return new ResponseEntity<>(structure, HttpStatus.OK);
		}
	 //get customer by id
	 public ResponseEntity<ResponseStructure<Customer>> fecthCustomerById(Integer customerId){
		Customer customer= customerRepository.findById(customerId)
				.orElseThrow(()-> new ResourceNotFoundException("The Id "+customerId+ " does not exist in the database"));
		
		ResponseStructure<Customer> structure = new ResponseStructure<>();
	    structure.setStatusCode(HttpStatus.OK.value());
	    structure.setMessage("Customers fetched successfully");
	    structure.setData(customer);

	    return new ResponseEntity<>(structure, HttpStatus.OK);
	 }
	 
	 //update the customer
	 
	 public ResponseEntity<ResponseStructure<Customer>> updateCustomer(int id, Customer customer) {

		    // Check if customer exists
		    Customer existingCustomer = customerRepository.findById(id)
		            .orElseThrow(() -> new ResourceNotFoundException("Customer not found"));

		    // Email uniqueness check
		    Optional<Customer> emailCheck = customerRepository.findByEmail(customer.getEmail());

		    if (emailCheck.isPresent() && !emailCheck.get().getCustomerId().equals(id)) {
		        throw new DataIntegrityViolationException("Email already exists");
		    }

		    // Contact uniqueness check
		    Optional<Customer> contactCheck = customerRepository.findByContact(customer.getContact());

		    if (contactCheck.isPresent() && !contactCheck.get().getCustomerId().equals(id)) {
		        throw new DataIntegrityViolationException("Contact already exists");
		    }

		    // Contact length validation
		    if (customer.getContact() == null ||
		            String.valueOf(customer.getContact()).length() != 10) {
		        throw new DataIntegrityViolationException("Contact must be exactly 10 digits");
		    }

		    // Update fields
		    existingCustomer.setCustomerName(customer.getCustomerName());
		    existingCustomer.setEmail(customer.getEmail());
		    existingCustomer.setContact(customer.getContact());
		    existingCustomer.setAddress(customer.getAddress());

		    Customer updatedCustomer = customerRepository.save(existingCustomer);

		    ResponseStructure<Customer> structure = new ResponseStructure<>();
		    structure.setStatusCode(HttpStatus.OK.value());
		    structure.setMessage("Customer updated successfully");
		    structure.setData(updatedCustomer);

		    return new ResponseEntity<>(structure, HttpStatus.OK);
		}
	 //delete the customer
	 public ResponseEntity<ResponseStructure<String>> deleteCustomer(int id) {

		    Customer customer = customerRepository.findById(id)
		            .orElseThrow(() -> new NoRecordFoundException("Customer not found"));

		    customerRepository.delete(customer);

		    ResponseStructure<String> structure = new ResponseStructure<>();
		    structure.setStatusCode(HttpStatus.OK.value());
		    structure.setMessage("Customer deleted successfully");
		    structure.setData("Deleted customer with ID: " + id);

		    return new ResponseEntity<>(structure, HttpStatus.OK);
		}
	 //getByContact no
	 public ResponseEntity<ResponseStructure<Customer>> getCustomerByContact(Long contact) {

		    Customer customer = customerRepository.findByContact(contact)
		            .orElseThrow(() ->
		                    new NoRecordFoundException("Customer not found with contact: " + contact));

		    ResponseStructure<Customer> structure = new ResponseStructure<>();
		    structure.setStatusCode(HttpStatus.OK.value());
		    structure.setMessage("Customer fetched successfully");
		    structure.setData(customer);

		    return new ResponseEntity<>(structure, HttpStatus.OK);
		}
	
}
