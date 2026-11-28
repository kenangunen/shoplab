package com.shoplab.customer.service;

import com.shoplab.customer.domain.Customer;
import com.shoplab.customer.domain.CustomerNotFoundException;
import com.shoplab.customer.domain.EmailAlreadyTakenException;
import com.shoplab.customer.repository.CustomerRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.Clock;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
public class CustomerService {
    private final CustomerRepository customerRepository;
    private final Clock clock;


    public Customer register(String email, String firstName, String lastName, String phone) {
        Customer customer = Customer.register(
            email, firstName, lastName, phone, clock.instant()
        );

        boolean isRegistered = customerRepository.addIfEmailNotTaken(customer);
        if (!isRegistered) {
            throw new EmailAlreadyTakenException(customer.getEmail());
        }

        log.info("Customer {} registered", customer.getId());

        return customer;
    }

    public Customer getById(UUID id) {
        log.debug("Fetching customer {}", id);
        return findCustomerOrThrow(id);
    }

    // PATCH: null gelen alan "dokunma" demek, mevcut değer korunur.
    // Telefonu silmek için istemci phone: "" gönderir; Customer bunu null'a çevirir.
    public Customer update(UUID id, String firstName, String lastName, String phone) {
        Customer customer = findCustomerOrThrow(id);

        String newFirstName = firstName != null ? firstName : customer.getFirstName();
        String newLastName = lastName != null ? lastName : customer.getLastName();
        String newPhone = phone != null ? phone : customer.getPhone();

        customer.updateDetails(newFirstName, newLastName, newPhone, clock.instant());
        customerRepository.update(customer);

        log.info("Customer {} updated", id);

        return customer;
    }

    public void deactivate(UUID id) {
        Customer customer = findCustomerOrThrow(id);
        customer.deactivate(clock.instant());

        customerRepository.update(customer);

        log.info("Customer {} deactivated", id);
    }


    private Customer findCustomerOrThrow(UUID id) {
        return customerRepository.findById(id)
            .orElseThrow(() -> new CustomerNotFoundException(id));
    }

}
