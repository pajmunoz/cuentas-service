package com.banco.cuentas_service.web;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;
@RestController
public class SaludoController {
    @GetMapping("/api/saludo")
    public String saludo() {
        return "Microservicio de cuentas activo";
    }
}