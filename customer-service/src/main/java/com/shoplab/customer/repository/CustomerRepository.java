package com.shoplab.customer.repository;

import com.shoplab.customer.domain.Customer;

import java.util.Optional;
import java.util.UUID;

public interface CustomerRepository {

    boolean addIfEmailNotTaken(Customer customer);

    void update(Customer customer);

    Optional<Customer> findById(UUID id);
}
