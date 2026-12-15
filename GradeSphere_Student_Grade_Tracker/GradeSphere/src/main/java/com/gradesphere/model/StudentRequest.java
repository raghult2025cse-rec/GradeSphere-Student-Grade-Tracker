
package com.gradesphere.model;

import jakarta.validation.constraints.*;
import java.math.BigDecimal;

public record StudentRequest(
    @NotBlank @Size(max=120) String fullName,
    @NotBlank @Size(max=40) String registerNumber,
    @NotBlank @Size(max=100) String department,
    @NotBlank @Size(max=30) String academicYear,

    @NotNull @DecimalMin("0.0") @DecimalMax("100.0") BigDecimal mark1,
    @NotNull @DecimalMin("0.0") @DecimalMax("100.0") BigDecimal mark2,
    @NotNull @DecimalMin("0.0") @DecimalMax("100.0") BigDecimal mark3,
    @NotNull @DecimalMin("0.0") @DecimalMax("100.0") BigDecimal mark4,
    @NotNull @DecimalMin("0.0") @DecimalMax("100.0") BigDecimal mark5,
    @NotNull @DecimalMin("0.0") @DecimalMax("100.0") BigDecimal mark6
) {}
