package com.saludo.mssaludo.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;

/** Datos que el cliente envía para crear o actualizar un carro (sin id). */
public record CarroRequest(
        @NotBlank @Size(max = 50) String marca,
        @NotBlank @Size(max = 50) String modelo,
        @NotNull @Min(1900) @Max(2100) Integer anio,
        @NotBlank @Size(max = 30) String color,
        @NotBlank @Size(max = 10) String placa,
        @NotNull @PositiveOrZero BigDecimal precio,
        @NotNull @PositiveOrZero Integer kilometraje
) {
}
