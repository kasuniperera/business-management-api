package com.businessmanagement.service;

import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import com.businessmanagement.dto.CustomerRequest;
import com.businessmanagement.dto.CustomerResponse;
import com.businessmanagement.entity.Customer;

public interface CustomerService {

	Customer saveCustomer(Customer customer);

	List<Customer> getAllCustomers();

	CustomerResponse createCustomer(CustomerRequest request);

	Page<CustomerResponse> getAllCustomerResponse(Pageable pageable);

	CustomerResponse updateCustomer(Long id, CustomerRequest request);

	void deleteCustomer(Long id);
	
	Page<CustomerResponse> searchCustomersByName(String name, Pageable pageable);

	Page<CustomerResponse> searchCustomersByEmail(String email,Pageable pageable);
}
