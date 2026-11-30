package com.businessmanagement.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public class CustomerRequest {
	
	@NotBlank(message = "Customer name is required")
	@Pattern(
		    regexp = "^[\\p{L}]+([ '\\-][\\p{L}]+)*$",
		    message = "Name can contain only letters, spaces, hyphens, and apostrophes"
		)
	@Size(min = 2, max = 100,
    message = "Customer name must be between 2 and 100 characters")
	@Schema(
		    description = "Customer full name",
		    example = "Kasun Perera"
		)
	private String name;
	
	@NotBlank(message = "Email is required")
	@Email(message = "Please provide a valid email")
	@Size(max = 150, message = "Email must not exceed 150 characters")
	@Schema(
		    description = "Customer email address",
		    example = "kasun@example.com"
		)
	private String email;
	
	@NotBlank(message = "Phone number is required")
	@Pattern(
		    regexp = "^[0-9]{10,15}$",
		    message = "Phone number must contain 10 to 15 digits"
		)
	@Schema(
		    description = "Customer phone number",
		    example = "0771234567"
		)
	private String phone;
	
	public CustomerRequest() {
		
	}
	
	public CustomerRequest(String name, String email, String phone) {
        this.name = name;
        this.email = email;
        this.phone = phone;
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
