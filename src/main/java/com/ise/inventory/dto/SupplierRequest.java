package com.ise.inventory.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public class SupplierRequest {

    @NotBlank(message = "Supplier name is required")
    @Size(max = 120, message = "Supplier name cannot exceed 120 characters")
    private String name;

    @NotBlank(message = "Supplier email is required")
    @Email(message = "Supplier email must be valid")
    @Size(max = 120, message = "Supplier email cannot exceed 120 characters")
    private String email;

    @NotBlank(message = "Supplier phone is required")
    @Pattern(regexp = "^[0-9+\\- ]{7,20}$", message = "Supplier phone must be valid")
    private String phone;

    @NotBlank(message = "Supplier address is required")
    @Size(max = 200, message = "Supplier address cannot exceed 200 characters")
    private String address;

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

    public String getAddress() {
        return address;
    }

    public void setAddress(String address) {
        this.address = address;
    }
}
