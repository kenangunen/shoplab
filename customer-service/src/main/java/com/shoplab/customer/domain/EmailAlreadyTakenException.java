package com.shoplab.customer.domain;

import lombok.Getter;

@Getter
public class EmailAlreadyTakenException extends RuntimeException {

    private final String email;

    public EmailAlreadyTakenException(String email) {
        super("Email is already registered");
        this.email = email;
    }

}
