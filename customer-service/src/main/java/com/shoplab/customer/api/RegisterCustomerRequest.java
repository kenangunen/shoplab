package com.shoplab.customer.api;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record RegisterCustomerRequest(
    @NotBlank(message = "Email is required")
    @Pattern(
        regexp = "^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$",
        message = "Please provide a valid email address"
    )
    String email,

    @NotBlank(message = "First name is required")
    @Size(max = 100, message = "First name must be at most 100 characters")
    String firstName,

    @NotBlank(message = "Last name is required")
    @Size(max = 100, message = "Last name must be at most 100 characters")
    String lastName,

    // İsteğe bağlı: null gelirse @Pattern kontrol etmez
    @Pattern(
        regexp = "^\\+905\\d{9}$",
        message = "Phone must be in +905XXXXXXXXX format"
    )
    String phone
) {
    // Doğrulama nesne oluştuktan sonra çalışır: regex kırpılmış email'i görür.
    // Böylece "Ayse@Example.com " gibi sonunda boşluk olan istek reddedilmez.
    public RegisterCustomerRequest {
        email = email == null ? null : email.strip();
    }
}
