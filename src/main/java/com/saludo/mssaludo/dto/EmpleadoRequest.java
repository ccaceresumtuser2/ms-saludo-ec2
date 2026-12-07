package com.saludo.mssaludo.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;
import java.time.LocalDate;

/** Datos que el cliente envía para crear o actualizar un empleado (sin id). */
public record EmpleadoRequest(
        @NotBlank @Size(max = 50) String nombre,
        @NotBlank @Size(max = 50) String apellido,
        @NotBlank @Size(max = 50) String cargo,
        @NotNull @PositiveOrZero BigDecimal salario,
        @NotNull LocalDate fechaIngreso,
        @Email @Size(max = 100) String email
) {
}
