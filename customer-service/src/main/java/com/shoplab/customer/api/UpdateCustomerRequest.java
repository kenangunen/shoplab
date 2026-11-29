package com.shoplab.customer.api;

import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

// PATCH gövdesi: her alan isteğe bağlı, null gelen alan "dokunma" demek.
// @Pattern ve @Size null'ı geçerli sayar, sadece değer geldiğinde kontrol eder.
public record UpdateCustomerRequest(
    // null geçer, "" veya "   " reddedilir
    @Pattern(regexp = ".*\\S.*", message = "First name must not be blank")
    @Size(max = 100, message = "First name must be at most 100 characters")
    String firstName,

    @Pattern(regexp = ".*\\S.*", message = "Last name must not be blank")
    @Size(max = 100, message = "Last name must be at most 100 characters")
    String lastName,

    // "" geçerli: telefonu silmek için kullanılır
    @Pattern(
        regexp = "^(\\+905\\d{9})?$",
        message = "Phone must be in +905XXXXXXXXX format or empty"
    )
    String phone
) {
}
