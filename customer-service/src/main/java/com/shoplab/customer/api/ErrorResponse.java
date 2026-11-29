package com.shoplab.customer.api;

// Hata cevabının gövdesi.
public record ErrorResponse(String code, String message) {
}
