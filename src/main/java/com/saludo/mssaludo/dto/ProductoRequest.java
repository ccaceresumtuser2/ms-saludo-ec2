package com.saludo.mssaludo.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;

/** Datos que el cliente envía para crear o actualizar un producto (sin id). */
public record ProductoRequest(
        @NotBlank @Size(max = 100) String nombre,
        @NotBlank @Size(max = 50) String categoria,
        @NotNull @PositiveOrZero BigDecimal precio,
        @NotNull @PositiveOrZero Integer stock
) {
}
