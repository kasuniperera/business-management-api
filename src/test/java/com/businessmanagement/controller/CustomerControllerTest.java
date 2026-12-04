package com.businessmanagement.controller;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;

import java.util.List;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import com.businessmanagement.dto.CustomerRequest;
import com.businessmanagement.dto.CustomerResponse;
import com.businessmanagement.exception.CustomerNotFoundException;
import com.businessmanagement.exception.DuplicateEmailException;
import com.businessmanagement.exception.DuplicatePhoneException;
import com.businessmanagement.service.CustomerService;

@WebMvcTest(CustomerController.class)
public class CustomerControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private CustomerService customerService;
    
    @Test
    void shouldGetAllCustomers() throws Exception {

        CustomerResponse customer = new CustomerResponse(
                1L,
                "Kasun Perera",
                "kasun@example.com",
                "0771234567"
        );

        Page<CustomerResponse> customerPage = new PageImpl<>(
        		List.of(customer),
        		PageRequest.of(0, 10),
        		1);
        
        when(customerService.getAllCustomerResponse(any(Pageable.class)))
                .thenReturn(customerPage);

        mockMvc.perform(get("/api/customers?page=0&size=10"))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.content[0].name").value("Kasun Perera"))
                .andExpect(jsonPath("$.totalElements").value(1))
                .andExpect(jsonPath("$.totalPages").value(1));
    }
    
    @Test
    void shouldCreateCustomer() throws Exception {

        CustomerRequest request = new CustomerRequest(
                "Kasun Perera",
                "kasun@example.com",
                "0771234567"
        );

        CustomerResponse response = new CustomerResponse(
                1L,
                "Kasun Perera",
                "kasun@example.com",
                "0771234567"
        );

        when(customerService.createCustomer(any(CustomerRequest.class)))
                .thenReturn(response);

        mockMvc.perform(post("/api/customers")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {
                            "name": "Kasun Perera",
                            "email": "kasun@example.com",
                            "phone": "0771234567"
                        }
                        """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.name").value("Kasun Perera"));
    }
    
    @Test
    void shouldUpdateCustomer() throws Exception {

        CustomerResponse response = new CustomerResponse(
                1L,
                "Kasun Perera",
                "kasun@example.com",
                "0771234567"
        );

        when(customerService.updateCustomer(
                org.mockito.ArgumentMatchers.eq(1L),
                any(CustomerRequest.class)))
                .thenReturn(response);

        mockMvc.perform(put("/api/customers/1")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {
                            "name": "Kasun Perera",
                            "email": "kasun@example.com",
                            "phone": "0771234567"
                        }
                        """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.name").value("Kasun Perera"));
    }
    
    @Test
    void shouldDeleteCustomer() throws Exception {

        doNothing().when(customerService).deleteCustomer(1L);

        mockMvc.perform(delete("/api/customers/1"))
                .andExpect(status().isNoContent());

        verify(customerService).deleteCustomer(1L);
    }
    
    @Test
    void shouldRejectCustomerWithInvalidName() throws Exception {

        mockMvc.perform(post("/api/customers")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {
                            "name": "Kasun123",
                            "email": "kasun@example.com",
                            "phone": "0771234567"
                        }
                        """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.name").exists());

        verifyNoInteractions(customerService);
    }
    
    @Test
    void shouldReturnConflictWhenEmailAlreadyExists() throws Exception {

        when(customerService.createCustomer(any(CustomerRequest.class)))
                .thenThrow(new DuplicateEmailException(
                        "Email address is already registered"));

        mockMvc.perform(post("/api/customers")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {
                            "name": "Kasun Perera",
                            "email": "kasun@example.com",
                            "phone": "0771234567"
                        }
                        """))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.message")
                        .value("Email address is already registered"));
    }
    
    @Test
    void shouldReturnConflictWhenPhoneAlreadyExists() throws Exception {

        when(customerService.createCustomer(any(CustomerRequest.class)))
                .thenThrow(new DuplicatePhoneException(
                        "Phone number is already registered"));

        mockMvc.perform(post("/api/customers")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {
                            "name": "Kasun Perera",
                            "email": "kasun@example.com",
                            "phone": "0771234567"
                        }
                        """))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.message")
                        .value("Phone number is already registered"));
    }
    
    @Test
    void shouldReturnNotFoundWhenCustomerDoesNotExist() throws Exception {

        when(customerService.updateCustomer(
                org.mockito.ArgumentMatchers.eq(9999L),
                any(CustomerRequest.class)))
                .thenThrow(new CustomerNotFoundException(
                        "Customer not found with id: 9999"));

        mockMvc.perform(put("/api/customers/9999")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {
                            "name": "Kasun Perera",
                            "email": "kasun@example.com",
                            "phone": "0771234567"
                        }
                        """))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message")
                        .value("Customer not found with id: 9999"));
    }
    
    @Test
    void shouldReturnNotFoundWhenDeletingNonExistingCustomer() throws Exception {

        doThrow(new CustomerNotFoundException(
                "Customer not found with id: 9999"))
                .when(customerService).deleteCustomer(9999L);

        mockMvc.perform(delete("/api/customers/9999"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message")
                        .value("Customer not found with id: 9999"));
    }
    
    @Test
    void shouldSearchCustomersByName() throws Exception {

        CustomerResponse customer = new CustomerResponse(
                1L,
                "Kasun Perera",
                "kasun@gmail.com",
                "0771234567"
        );

        Page<CustomerResponse> customerPage = new PageImpl<>(
                List.of(customer),
                PageRequest.of(0, 10),
                1
        );

        when(customerService.searchCustomersByName(
                org.mockito.ArgumentMatchers.eq("Kasun"),
                any(Pageable.class)))
                .thenReturn(customerPage);

        mockMvc.perform(get("/api/customers/search/name")
                .param("name", "Kasun")
                .param("page", "0")
                .param("size", "10")
                .param("sort", "name,asc"))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.content[0].id").value(1))
                .andExpect(jsonPath("$.content[0].name").value("Kasun Perera"))
                .andExpect(jsonPath("$.content[0].email").value("kasun@gmail.com"))
                .andExpect(jsonPath("$.totalElements").value(1))
                .andExpect(jsonPath("$.totalPages").value(1));
    }
    
    @Test
    void shouldSearchCustomersByEmail() throws Exception {

        CustomerResponse customer = new CustomerResponse(
                1L,
                "Kasun Perera",
                "kasun@gmail.com",
                "0771234567"
        );

        Page<CustomerResponse> customerPage = new PageImpl<>(
                List.of(customer),
                PageRequest.of(0, 10),
                1
        );

        when(customerService.searchCustomersByEmail(
                org.mockito.ArgumentMatchers.eq("gmail"),
                any(Pageable.class)))
                .thenReturn(customerPage);

        mockMvc.perform(get("/api/customers/search/email")
                .param("email", "gmail")
                .param("page", "0")
                .param("size", "10")
                .param("sort", "email,asc"))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.content[0].id").value(1))
                .andExpect(jsonPath("$.content[0].name").value("Kasun Perera"))
                .andExpect(jsonPath("$.content[0].email").value("kasun@gmail.com"))
                .andExpect(jsonPath("$.totalElements").value(1))
                .andExpect(jsonPath("$.totalPages").value(1));
    }
}
