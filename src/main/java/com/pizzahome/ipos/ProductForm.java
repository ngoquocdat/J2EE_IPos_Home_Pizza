package com.pizzahome.ipos;

import java.math.BigDecimal;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

record ProductForm(
        @NotBlank @Size(max = 120) String name,
        @NotNull Long categoryId,
        @NotNull @DecimalMin("1") @Digits(integer = 12, fraction = 0) BigDecimal price) {
}
