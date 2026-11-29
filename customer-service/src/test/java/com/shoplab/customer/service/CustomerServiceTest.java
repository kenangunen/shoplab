package com.shoplab.customer.service;

import com.shoplab.customer.domain.Customer;
import com.shoplab.customer.domain.CustomerNotFoundException;
import com.shoplab.customer.domain.CustomerStatus;
import com.shoplab.customer.domain.EmailAlreadyTakenException;
import com.shoplab.customer.repository.InMemoryCustomerRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

// Spring yok: service'i elle kuruyoruz. Testler milisaniyede çalışır.
class CustomerServiceTest {

    // Sabit saat: createdAt ve updatedAt her çalıştırmada aynı değeri alır
    private static final Instant NOW = Instant.parse("2026-01-01T10:00:00Z");

    private CustomerService service;

    // Her testten önce çalışır: her test boş bir depoyla başlar, testler birbirini etkilemez
    @BeforeEach
    void setUp() {
        Clock clock = Clock.fixed(NOW, ZoneOffset.UTC);
        service = new CustomerService(new InMemoryCustomerRepository(), clock);
    }

    @Test
    void register_returnsActiveCustomerWithNormalizedEmailAndTimestamps() {
        Customer customer = service.register(" Ayse@Example.com ", "Ayşe", "Yılmaz", "+905321112233");

        assertThat(customer.getId()).isNotNull();
        assertThat(customer.getEmail()).isEqualTo("ayse@example.com");
        assertThat(customer.getStatus()).isEqualTo(CustomerStatus.ACTIVE);
        assertThat(customer.getCreatedAt()).isEqualTo(NOW);
        assertThat(customer.getUpdatedAt()).isEqualTo(NOW);
    }

    @Test
    void register_rejectsSameEmailRegardlessOfCase() {
        service.register("Ayse@Example.com", "Ayşe", "Yılmaz", null);

        assertThatThrownBy(() -> service.register("ayse@example.com", "Başka", "Biri", null))
            .isInstanceOf(EmailAlreadyTakenException.class);
    }

    @Test
    void getById_returnsRegisteredCustomer() {
        Customer registered = service.register("ayse@example.com", "Ayşe", "Yılmaz", null);

        Customer found = service.getById(registered.getId());

        assertThat(found.getId()).isEqualTo(registered.getId());
    }

    @Test
    void getById_throwsWhenCustomerDoesNotExist() {
        UUID unknownId = UUID.randomUUID();

        assertThatThrownBy(() -> service.getById(unknownId))
            .isInstanceOf(CustomerNotFoundException.class)
            .hasMessageContaining(unknownId.toString());
    }

    @Test
    void update_changesOnlyTheFieldsThatWereSent() {
        Customer registered = service.register("ayse@example.com", "Ayşe", "Yılmaz", "+905321112233");

        // PATCH: sadece telefon geldi, ad ve soyad null
        Customer updated = service.update(registered.getId(), null, null, "+905559998877");

        assertThat(updated.getFirstName()).isEqualTo("Ayşe");
        assertThat(updated.getLastName()).isEqualTo("Yılmaz");
        assertThat(updated.getPhone()).isEqualTo("+905559998877");
    }

    @Test
    void update_removesPhoneWhenEmptyStringIsSent() {
        Customer registered = service.register("ayse@example.com", "Ayşe", "Yılmaz", "+905321112233");

        Customer updated = service.update(registered.getId(), null, null, "");

        assertThat(updated.getPhone()).isNull();
    }

    @Test
    void update_throwsWhenCustomerDoesNotExist() {
        assertThatThrownBy(() -> service.update(UUID.randomUUID(), "Ayşe", null, null))
            .isInstanceOf(CustomerNotFoundException.class);
    }

    @Test
    void deactivate_keepsCustomerButMarksItDeactivated() {
        Customer registered = service.register("ayse@example.com", "Ayşe", "Yılmaz", null);

        service.deactivate(registered.getId());

        // Kural 3: silinmez, hâlâ bulunur
        Customer found = service.getById(registered.getId());
        assertThat(found.getStatus()).isEqualTo(CustomerStatus.DEACTIVATED);
    }
}
