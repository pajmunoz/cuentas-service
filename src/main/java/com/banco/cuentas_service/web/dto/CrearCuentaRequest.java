package com.banco.cuentas_service.web.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.PositiveOrZero;
import java.math.BigDecimal;
public record CrearCuentaRequest(
        @NotBlank String numero,
        @NotBlank String titular,
        @PositiveOrZero BigDecimal saldoInicial) {
}