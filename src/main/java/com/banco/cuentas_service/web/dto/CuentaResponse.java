package com.banco.cuentas_service.web.dto;

import java.math.BigDecimal;
public record CuentaResponse(
        Long id, String numero, String titular, BigDecimal saldo) {
}
