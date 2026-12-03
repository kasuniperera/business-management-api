package com.businessmanagement.service;

import java.util.List;

import com.businessmanagement.dto.CustomerRequest;
import com.businessmanagement.dto.CustomerResponse;
import com.businessmanagement.entity.Customer;

public interface CustomerService {

	Customer saveCustomer(Customer customer);

	List<Customer> getAllCustomers();

	CustomerResponse createCustomer(CustomerRequest request);

	List<CustomerResponse> getAllCustomerResponse();

	CustomerResponse updateCustomer(Long id, CustomerRequest request);

	void deleteCustomer(Long id);
}
