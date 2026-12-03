package com.businessmanagement.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.any;

import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.businessmanagement.dto.CustomerRequest;
import com.businessmanagement.dto.CustomerResponse;
import com.businessmanagement.entity.Customer;
import com.businessmanagement.exception.CustomerNotFoundException;
import com.businessmanagement.exception.DuplicateEmailException;
import com.businessmanagement.exception.DuplicatePhoneException;
import com.businessmanagement.repository.CustomerRepository;
import com.businessmanagement.service.impl.CustomerServiceImpl;

@ExtendWith(MockitoExtension.class)
public class CustomerServiceImplTest {

	@Mock
    private CustomerRepository customerRepository;

    @InjectMocks
    private CustomerServiceImpl customerService;

    @Test
    void shouldCreateCustomer() {

        CustomerRequest request = new CustomerRequest(
                "Kasun Perera",
                "kasun@gmail.com",
                "0771234567"
        );

        Customer savedCustomer = new Customer(
                "Kasun Perera",
                "kasun@gmail.com",
                "0771234567"
        );

        savedCustomer.setId(1L);

        when(customerRepository.save(org.mockito.ArgumentMatchers.any(Customer.class)))
                .thenReturn(savedCustomer);

        CustomerResponse response = customerService.createCustomer(request);

        assertEquals(1L, response.getId());
        assertEquals("Kasun Perera", response.getName());
        assertEquals("kasun@gmail.com", response.getEmail());

        verify(customerRepository).save(org.mockito.ArgumentMatchers.any(Customer.class));
    }
    
    @Test
    void shouldGetAllCustomers() {

        Customer customer = new Customer(
                "Kasun Perera",
                "kasun@gmail.com",
                "0771234567"
        );

        customer.setId(1L);

        when(customerRepository.findAll())
                .thenReturn(List.of(customer));

        List<CustomerResponse> response = customerService.getAllCustomerResponse();

        assertEquals(1, response.size());
        assertEquals("Kasun Perera", response.get(0).getName());

        verify(customerRepository).findAll();
    }
    
    @Test
    void shouldUpdateCustomer() {

        Customer existingCustomer = new Customer(
                "Kasun Perera",
                "kasun@gmail.com",
                "0771234567"
        );

        existingCustomer.setId(1L);

        CustomerRequest request = new CustomerRequest(
                "Kasun Updated",
                "updated@gmail.com",
                "0712345678"
        );

        when(customerRepository.findById(1L))
                .thenReturn(java.util.Optional.of(existingCustomer));

        when(customerRepository.save(existingCustomer))
                .thenReturn(existingCustomer);

        CustomerResponse response = customerService.updateCustomer(1L, request);

        assertEquals("Kasun Updated", response.getName());
        assertEquals("updated@gmail.com", response.getEmail());
        assertEquals("0712345678", response.getPhone());

        verify(customerRepository).save(existingCustomer);
    }
    
    @Test
    void shouldDeleteCustomer() {

        Customer customer = new Customer(
                "Kasun Perera",
                "kasun@gmail.com",
                "0771234567"
        );

        customer.setId(1L);

        when(customerRepository.findById(1L))
                .thenReturn(java.util.Optional.of(customer));

        customerService.deleteCustomer(1L);

        verify(customerRepository).findById(1L);
        verify(customerRepository).delete(customer);
    }
    
    @Test
    void shouldThrowExceptionWhenEmailAlreadyExists() {

        CustomerRequest request = new CustomerRequest(
                "Kasun Perera",
                "kasun@example.com",
                "0771234567"
        );

        when(customerRepository.existsByEmail("kasun@example.com"))
                .thenReturn(true);

        assertThrows(DuplicateEmailException.class,
                () -> customerService.createCustomer(request));

        verify(customerRepository, never()).save(any(Customer.class));
    }
    
    @Test
    void shouldThrowExceptionWhenPhoneAlreadyExists() {

        CustomerRequest request = new CustomerRequest(
                "Kasun Perera",
                "kasun@example.com",
                "0771234567"
        );

        when(customerRepository.existsByEmail("kasun@example.com"))
                .thenReturn(false);

        when(customerRepository.existsByPhone("0771234567"))
                .thenReturn(true);

        assertThrows(DuplicatePhoneException.class,
                () -> customerService.createCustomer(request));

        verify(customerRepository, never()).save(any(Customer.class));
    }
    
    @Test
    void shouldThrowExceptionWhenCustomerNotFound() {

        CustomerRequest request = new CustomerRequest(
                "Kasun Perera",
                "kasun@example.com",
                "0771234567"
        );

        when(customerRepository.existsByEmailAndIdNot(
                "kasun@example.com", 9999L)).thenReturn(false);

        when(customerRepository.existsByPhoneAndIdNot(
                "0771234567", 9999L)).thenReturn(false);

        when(customerRepository.findById(9999L))
                .thenReturn(Optional.empty());

        assertThrows(CustomerNotFoundException.class,
                () -> customerService.updateCustomer(9999L, request));

        verify(customerRepository, never()).save(any(Customer.class));
    }
    
    @Test
    void shouldThrowExceptionWhenDeletingNonExistingCustomer() {

        when(customerRepository.findById(9999L))
                .thenReturn(Optional.empty());

        assertThrows(CustomerNotFoundException.class,
                () -> customerService.deleteCustomer(9999L));

        verify(customerRepository, never()).delete(any(Customer.class));
    }
}
