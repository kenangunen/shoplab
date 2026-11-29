package com.shoplab.customer.api;

import com.shoplab.customer.domain.Customer;
import com.shoplab.customer.domain.CustomerNotFoundException;
import com.shoplab.customer.domain.EmailAlreadyTakenException;
import com.shoplab.customer.service.CustomerService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.time.Instant;
import java.util.UUID;

import static org.hamcrest.Matchers.endsWith;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.ArgumentMatchers.isNull;
import static org.mockito.BDDMockito.given;
import static org.mockito.BDDMockito.willThrow;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

// Sadece web dilimi ayağa kalkar: controller, GlobalExceptionHandler, Jackson, doğrulama.
// Service yüklenmez, yerine mock konur: burada iş kuralını değil, HTTP'ye çeviriyi test ediyoruz.
@WebMvcTest(CustomerController.class)
class CustomerControllerTest {

    private static final String BASE = "/api/v1/customers";
    private static final Instant NOW = Instant.parse("2026-01-01T10:00:00Z");

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private CustomerService customerService;

    private Customer sampleCustomer() {
        return Customer.register("ayse@example.com", "Ayşe", "Yılmaz", "+905321112233", NOW);
    }

    // --- POST /customers ---

    @Test
    void register_returns201WithLocationAndBody() throws Exception {
        Customer customer = sampleCustomer();
        given(customerService.register(any(), any(), any(), any())).willReturn(customer);

        mockMvc.perform(post(BASE)
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                    {"email":"Ayse@Example.com ","firstName":"Ayşe","lastName":"Yılmaz","phone":"+905321112233"}
                    """))
            .andExpect(status().isCreated())
            .andExpect(header().string("Location", endsWith(BASE + "/" + customer.getId())))
            .andExpect(jsonPath("$.id").value(customer.getId().toString()))
            .andExpect(jsonPath("$.email").value("ayse@example.com"))
            .andExpect(jsonPath("$.phone").value("+905321112233"))   // alan adı sözleşmedeki gibi "phone"
            .andExpect(jsonPath("$.status").value("ACTIVE"));
    }

    @Test
    void register_returns400WhenPhoneFormatIsInvalid() throws Exception {
        mockMvc.perform(post(BASE)
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                    {"email":"ayse@example.com","firstName":"Ayşe","lastName":"Yılmaz","phone":"0532"}
                    """))
            .andExpect(status().isBadRequest());

        // Doğrulama controller metodundan önce çalışır: service hiç çağrılmamalı
        verifyNoInteractions(customerService);
    }

    @Test
    void register_returns409WhenEmailIsTaken() throws Exception {
        given(customerService.register(any(), any(), any(), any()))
            .willThrow(new EmailAlreadyTakenException("ayse@example.com"));

        mockMvc.perform(post(BASE)
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                    {"email":"ayse@example.com","firstName":"Ayşe","lastName":"Yılmaz"}
                    """))
            .andExpect(status().isConflict())
            .andExpect(jsonPath("$.code").value("CUSTOMER_EMAIL_TAKEN"));
    }

    // --- GET /customers/{id} ---

    @Test
    void getById_returns404WhenCustomerDoesNotExist() throws Exception {
        UUID id = UUID.randomUUID();
        given(customerService.getById(id)).willThrow(new CustomerNotFoundException(id));

        mockMvc.perform(get(BASE + "/" + id))
            .andExpect(status().isNotFound())
            .andExpect(jsonPath("$.code").value("RESOURCE_NOT_FOUND"));
    }

    @Test
    void getById_doesNotExposeInternalFields() throws Exception {
        Customer customer = sampleCustomer();
        given(customerService.getById(customer.getId())).willReturn(customer);

        // Kural 5: cevap iç modeli değil CustomerResponse'u yansıtır; updatedAt sözleşmede yok
        mockMvc.perform(get(BASE + "/" + customer.getId()))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.createdAt").exists())
            .andExpect(jsonPath("$.updatedAt").doesNotExist());
    }

    // --- PATCH /customers/{id} ---

    @Test
    void update_returns400WhenEmailIsSent() throws Exception {
        // Kural 2: email değiştirilemez; sessizce yok sayılmaz, istek reddedilir
        mockMvc.perform(patch(BASE + "/" + UUID.randomUUID())
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                    {"email":"yeni@example.com"}
                    """))
            .andExpect(status().isBadRequest());

        verifyNoInteractions(customerService);
    }

    @Test
    void update_passesOnlySentFieldsAndReturns200() throws Exception {
        Customer customer = sampleCustomer();
        given(customerService.update(eq(customer.getId()), isNull(), isNull(), eq("+905559998877")))
            .willReturn(customer);

        // Sadece telefon gönderildi: ad ve soyad service'e null olarak gitmeli
        mockMvc.perform(patch(BASE + "/" + customer.getId())
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                    {"phone":"+905559998877"}
                    """))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.id").value(customer.getId().toString()));
    }

    // --- POST /customers/{id}/deactivate ---

    @Test
    void deactivate_returns204WithEmptyBody() throws Exception {
        mockMvc.perform(post(BASE + "/" + UUID.randomUUID() + "/deactivate"))
            .andExpect(status().isNoContent())
            .andExpect(content().string(""));
    }

    @Test
    void deactivate_returns404WhenCustomerDoesNotExist() throws Exception {
        UUID id = UUID.randomUUID();
        willThrow(new CustomerNotFoundException(id)).given(customerService).deactivate(id);

        mockMvc.perform(post(BASE + "/" + id + "/deactivate"))
            .andExpect(status().isNotFound());
    }
}
