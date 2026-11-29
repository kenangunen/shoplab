package com.shoplab.customer.api;

import com.shoplab.customer.domain.CustomerNotFoundException;
import com.shoplab.customer.domain.EmailAlreadyTakenException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestControllerAdvice;

// Bütün controller'lar için tek yakalama noktası: domain exception'larını HTTP cevabına çevirir.
// Service HTTP'yi bilmez; "hangi hata hangi durum koduna karşılık gelir" kararı burada verilir.
@Slf4j
@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(CustomerNotFoundException.class)
    @ResponseStatus(HttpStatus.NOT_FOUND)
    public ErrorResponse handleCustomerNotFound(CustomerNotFoundException ex) {
        log.debug("Customer {} not found", ex.getId());
        return new ErrorResponse("RESOURCE_NOT_FOUND", ex.getMessage());
    }

    @ExceptionHandler(EmailAlreadyTakenException.class)
    @ResponseStatus(HttpStatus.CONFLICT)
    public ErrorResponse handleEmailAlreadyTaken(EmailAlreadyTakenException ex) {
        // Email kişisel veri: log'a ve cevaba yazılmaz
        log.info("Registration rejected: email already taken");
        return new ErrorResponse("CUSTOMER_EMAIL_TAKEN", ex.getMessage());
    }
}
