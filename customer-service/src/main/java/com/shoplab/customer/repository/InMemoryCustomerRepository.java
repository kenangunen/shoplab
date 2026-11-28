package com.shoplab.customer.repository;

import com.shoplab.customer.domain.Customer;
import org.springframework.stereotype.Repository;

import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

@Repository
public class InMemoryCustomerRepository implements CustomerRepository {

    private final Map<UUID, Customer> customers = new ConcurrentHashMap<>();
    private final Map<String, UUID> emailIndex = new ConcurrentHashMap<>();

    @Override
    public boolean addIfEmailNotTaken(Customer customer){
        UUID existing = emailIndex.putIfAbsent(customer.getEmail(), customer.getId());

        // Dolu döndüyse email başkasına ait; null döndüyse email'i az önce biz rezerve ettik
        if (existing != null) {
            return false;
        }

        customers.put(customer.getId(), customer);
        return true;
    }

    @Override
    public void update(Customer customer) {
        customers.replace(customer.getId(), customer);
    }

    @Override
    public Optional<Customer> findById(UUID id) {
        return Optional.ofNullable(customers.get(id));
    }
}
