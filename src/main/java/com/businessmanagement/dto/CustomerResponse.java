package com.businessmanagement.dto;

import io.swagger.v3.oas.annotations.media.Schema;

public class CustomerResponse {

	@Schema(description = "Unique customer ID", example = "1")
	private Long id;
	@Schema(
		    description = "Customer full name",
		    example = "Kasun Perera"
		)
    private String name;
	@Schema(
		    description = "Customer email address",
		    example = "kasun@example.com"
		)
    private String email;
	@Schema(
		    description = "Customer phone number",
		    example = "0771234567"
		)
    private String phone;

    public CustomerResponse() {
    }

    public CustomerResponse(Long id, String name, String email, String phone) {
        this.id = id;
        this.name = name;
        this.email = email;
        this.phone = phone;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }
}
