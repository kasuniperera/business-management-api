package com.businessmanagement.repository;

import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import com.businessmanagement.entity.Customer;

public interface CustomerRepository extends JpaRepository<Customer, Long>{

	boolean existsByEmail(String email);
	boolean existsByPhone(String phone);
	boolean existsByEmailAndIdNot(String email, Long id);
	boolean existsByPhoneAndIdNot(String phone, Long id);
	Page<Customer> findByNameContainingIgnoreCase(String name,Pageable pageable);
	Page<Customer> findByEmailContainingIgnoreCase(String email,Pageable pageable);
}
