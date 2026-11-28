package com.shoplab.customer.domain;

import lombok.Getter;

import java.util.UUID;

@Getter
public class CustomerNotFoundException extends RuntimeException {
    private final UUID id;

    public CustomerNotFoundException(UUID id) {
        super("Customer not found: " + id);
        this.id = id;
    }
}
