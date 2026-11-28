package com.shoplab.customer.domain;

import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.ToString;

import java.time.Instant;
import java.util.Locale;
import java.util.Objects;
import java.util.UUID;

@Getter
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
@ToString(onlyExplicitlyIncluded = true)
public class Customer {

    @ToString.Include
    @EqualsAndHashCode.Include
    private final UUID id;

    private final String email;

    @ToString.Include
    private String firstName;

    @ToString.Include
    private String lastName;

    private String phone;
    private CustomerStatus status;
    private final Instant createdAt;
    private Instant updatedAt;

    private Customer(UUID id, String email, String firstName, String lastName, String phone, CustomerStatus status, Instant createdAt, Instant updatedAt) {
        this.id = Objects.requireNonNull(id, "Customer id cannot be null");
        this.email = normalizeEmail(email);
        this.firstName = requireText(firstName, "firstName");
        this.lastName = requireText(lastName, "lastName");
        this.phone = normalizePhone(phone);
        this.status = Objects.requireNonNull(status, "Customer status cannot be null");
        this.createdAt = Objects.requireNonNull(createdAt, "Customer createdAt cannot be null");
        this.updatedAt = Objects.requireNonNull(updatedAt, "Customer updatedAt cannot be null");
    }

    // Zaman dışarıdan gelir: service Clock'tan okur, test sabit bir değer verir
    public static Customer register(String email, String firstName, String lastName, String phone, Instant now) {
        return new Customer(UUID.randomUUID(), email, firstName, lastName, phone, CustomerStatus.ACTIVE, now, now);
    }

    // Status bilerek yok: status sadece kendi metotlarıyla değişir
    public void updateDetails(String firstName, String lastName, String phone, Instant now) {
        String validFirstName = requireText(firstName, "firstName");
        String validLastName = requireText(lastName, "lastName");

        this.firstName = validFirstName;
        this.lastName = validLastName;
        this.phone = normalizePhone(phone);
        touch(now);
    }

    public void deactivate(Instant now) {
        if (this.status == CustomerStatus.DEACTIVATED) {
            return;
        }
        this.status = CustomerStatus.DEACTIVATED;
        touch(now);
    }

    private void touch(Instant now) {
        this.updatedAt = Objects.requireNonNull(now, "now cannot be null");
    }

    // Locale.ROOT: Türkçe locale'de "I".toLowerCase() "ı" olur
    private static String normalizeEmail(String email) {
        return requireText(email, "email").toLowerCase(Locale.ROOT);
    }

    // "Telefon yok" tek bir şekilde saklansın: null
    private static String normalizePhone(String phone) {
        if (phone == null || phone.isBlank()) {
            return null;
        }
        return phone.trim();
    }

    private static String requireText(String value, String fieldName) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException(fieldName + " cannot be null or blank");
        }
        return value.trim();
    }
}
