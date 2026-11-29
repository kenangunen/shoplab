package com.shoplab.customer.api;

import com.shoplab.customer.domain.Customer;
import com.shoplab.customer.domain.CustomerStatus;

import java.time.Instant;
import java.util.UUID;

public record CustomerResponse(
    UUID id,
    String email,
    String firstName,
    String lastName,
    String phone,
    CustomerStatus status,
    Instant createdAt
) {
        public static CustomerResponse from(Customer customer) {
            return new CustomerResponse(
                customer.getId(),
                customer.getEmail(),
                customer.getFirstName(),
                customer.getLastName(),
                customer.getPhone(),
                customer.getStatus(),
                customer.getCreatedAt()
            );
        }
}
