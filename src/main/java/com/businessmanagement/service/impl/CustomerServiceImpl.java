package com.businessmanagement.service.impl;

import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import com.businessmanagement.dto.CustomerRequest;
import com.businessmanagement.dto.CustomerResponse;
import com.businessmanagement.entity.Customer;
import com.businessmanagement.exception.CustomerNotFoundException;
import com.businessmanagement.exception.DuplicateEmailException;
import com.businessmanagement.exception.DuplicatePhoneException;
import com.businessmanagement.repository.CustomerRepository;
import com.businessmanagement.service.CustomerService;

@Service
public class CustomerServiceImpl implements CustomerService{
	
	private static final Logger logger =
	        LoggerFactory.getLogger(CustomerServiceImpl.class);
	
	private final CustomerRepository customerRepository;
	
	public CustomerServiceImpl(CustomerRepository customerRepository) {
		this.customerRepository =customerRepository;
	}
	
	@Override
	public Customer saveCustomer(Customer customer) {
		return customerRepository.save(customer);
	}

	@Override
	public List<Customer> getAllCustomers(){
		return customerRepository.findAll();
	}
	
	@Override
	public CustomerResponse createCustomer(CustomerRequest request) {
		logger.info("Creating a new customer with email: {}", request.getEmail());
		 if (customerRepository.existsByEmail(request.getEmail())) {
			 	logger.warn("Customer creation failed. Email already exists: {}",
			            request.getEmail());
		        throw new DuplicateEmailException("Email address is already registered");
		    }
		 if (customerRepository.existsByPhone(request.getPhone())) {
			 logger.warn("Customer creation failed. Phone number already exists: {}",
			            request.getPhone());
			    throw new DuplicatePhoneException("Phone number is already registered");
			}
		Customer customer = new Customer();
		
		customer.setName(request.getName());
		customer.setEmail(request.getEmail());
		customer.setPhone(request.getPhone());
		
		Customer savedCustomer = customerRepository.save(customer);
		
		logger.info("Customer created successfully. Customer ID: {}",
		        savedCustomer.getId());
		
		return new CustomerResponse(
				savedCustomer.getId(),
				savedCustomer.getName(),
				savedCustomer.getEmail(),
				savedCustomer.getPhone());
	}
	
	@Override
	public Page<CustomerResponse> getAllCustomerResponse(Pageable pageable){
		logger.info("Fetching all customers");
		Page<Customer> customerPage =  customerRepository.findAll(pageable);
		return customerPage.map(customer -> new CustomerResponse(
				customer.getId(),
				customer.getName(),
				customer.getEmail(),
				customer.getPhone()));
	}
	
	@Override
	public CustomerResponse updateCustomer(Long id,CustomerRequest request) {
		logger.info("Updating customer with ID: {}", id);
		if (customerRepository.existsByEmailAndIdNot(request.getEmail(), id)) {

		    logger.warn("Customer update failed. Email already exists: {}",
		            request.getEmail());

		    throw new DuplicateEmailException(
		            "Email address is already registered");
		}
		if (customerRepository.existsByPhoneAndIdNot(request.getPhone(), id)) {

		    logger.warn("Customer update failed. Phone number already exists: {}",
		            request.getPhone());

		    throw new DuplicatePhoneException(
		            "Phone number is already registered");
		}
		Customer customer = customerRepository.findById(id)
				.orElseThrow(() -> new CustomerNotFoundException("Customer not found with id : " + id));
		
		customer.setName(request.getName());
		customer.setEmail(request.getEmail());
		customer.setPhone(request.getPhone());
		
		Customer updatedCustomer = customerRepository.save(customer);
		logger.info("Customer updated successfully. Customer ID: {}", id);
		return new CustomerResponse(
				updatedCustomer.getId(),
				updatedCustomer.getName(),
				updatedCustomer.getEmail(),
				updatedCustomer.getPhone());
				
	}
	
	@Override
	public void deleteCustomer(Long id) {
		logger.info("Deleting customer with ID: {}", id);
		Customer customer = customerRepository.findById(id)
				.orElseThrow(() -> new CustomerNotFoundException("Customer not found with id: "+id));
		
		customerRepository.delete(customer);
		logger.info("Customer deleted successfully. Customer ID: {}", id);
	}
	
	@Override
	public Page<CustomerResponse> searchCustomersByName(String name,Pageable pageble) {
	    Page<Customer> customerPage=customerRepository.findByNameContainingIgnoreCase(name,pageble);
	    return customerPage.map(customer-> new CustomerResponse(
	    		customer.getId(),
	    		customer.getName(),
	    		customer.getEmail(),
	    		customer.getPhone()));
	}

	@Override
	public Page<CustomerResponse> searchCustomersByEmail(String email,Pageable pageable) {
	    Page<Customer> customerPage=customerRepository.findByEmailContainingIgnoreCase(email,pageable);
	    return customerPage.map(customer -> new CustomerResponse(
	    		customer.getId(),
	    		customer.getName(),
	    		customer.getEmail(),
	    		customer.getPhone()));
	}
}
