package com.businessmanagement.controller;

import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springdoc.core.annotations.ParameterObject;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.businessmanagement.dto.CustomerRequest;
import com.businessmanagement.dto.CustomerResponse;
import com.businessmanagement.entity.Customer;
import com.businessmanagement.service.CustomerService;
import com.businessmanagement.service.impl.CustomerServiceImpl;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/customers")
@Tag(name = "Customer Management", description = "APIs for managing customer records")
public class CustomerController {
	
	private static final Logger logger =
	        LoggerFactory.getLogger(CustomerController.class);
	
	@Autowired
	private CustomerService customerService;
	
	public CustomerController (CustomerService customerService) {
		this.customerService = customerService;
	}
	
	@PostMapping
	@Operation(summary = "Create customer", description = "Creates a new customer record")
	@ApiResponse(responseCode = "201", description = "Customer created successfully")
	@ApiResponse(responseCode = "400", description = "Invalid customer details")
	@ApiResponse(responseCode = "409", description = "Email address or phone number already registered")
	public ResponseEntity<CustomerResponse> createCustomer(@Valid @RequestBody CustomerRequest request) {
		logger.info("Received request to create a customer");
		CustomerResponse response=customerService.createCustomer(request);
		return new ResponseEntity<>(response, HttpStatus.CREATED);
	}
	
	
	@GetMapping
	@Operation(summary = "Get all customers", description = "Retrieves all customer records")
	@ApiResponses(value = {
		    @ApiResponse(responseCode = "200", description = "Customers retrieved successfully")
		})
	public ResponseEntity<Page<CustomerResponse>> getAllCustomers(@ParameterObject Pageable pageable){
		logger.info("Received request to retrieve all customers");
		return ResponseEntity.ok(customerService.getAllCustomerResponse(pageable));
	}
	
	@PutMapping("/{id}")
	@Operation(summary = "Update customer", description = "Updates an existing customer record")
	@ApiResponses(value = {
			@ApiResponse(responseCode = "200", description = "Customer updated successfully"),
			@ApiResponse(responseCode = "400",description = "Invalid customer details"),
			@ApiResponse(responseCode = "409",description = "Email address or phone number already registered"),
			@ApiResponse(responseCode = "404",description = "Customer not found")
	})
	public CustomerResponse updateCustomer(@PathVariable Long id, @Valid @RequestBody CustomerRequest request) {
		logger.info("Received request to update customer with ID: {}", id);
		return customerService.updateCustomer(id, request);
	}
	
	@DeleteMapping("/{id}")
	@Operation(summary = "Delete customer", description = "Deletes a customer by ID")
	@ApiResponses(value = {
	    @ApiResponse(responseCode = "204", description = "Customer deleted successfully"),
	    @ApiResponse(responseCode = "404", description = "Customer not found")
	})
	public ResponseEntity<Void> deleteCustomer(@PathVariable Long id){
		logger.info("Received request to delete customer with ID: {}", id);
		customerService.deleteCustomer(id);
		return ResponseEntity.noContent().build();
	}
	
	@GetMapping("/search/name")
	public ResponseEntity<Page<CustomerResponse>> searchCustomersByName(
	        @RequestParam String name,@ParameterObject Pageable pageable) {
	    return ResponseEntity.ok(
	            customerService.searchCustomersByName(name,pageable)
	    );
	}

	@GetMapping("/search/email")
	public ResponseEntity<Page<CustomerResponse>> searchCustomersByEmail(
	        @RequestParam String email,@ParameterObject Pageable pageable) {
	    return ResponseEntity.ok(
	            customerService.searchCustomersByEmail(email,pageable)
	    );
	}

}
