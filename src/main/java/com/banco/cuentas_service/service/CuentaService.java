package com.banco.cuentas_service.service;

import com.banco.cuentas_service.domain.Cuenta;
import com.banco.cuentas_service.repository.CuentaRepository;
import com.banco.cuentas_service.web.dto.CrearCuentaRequest;
import com.banco.cuentas_service.web.dto.CuentaResponse;
import org.springframework.stereotype.Service;
import java.util.List;
@Service
public class CuentaService {
    private final CuentaRepository repository;
    public CuentaService(CuentaRepository repository) {
        this.repository = repository;
    }
    public CuentaResponse crear(CrearCuentaRequest request) {
        Cuenta cuenta = new Cuenta(
                request.numero(), request.titular(), request.saldoInicial());
        Cuenta guardada = repository.save(cuenta);
        return toResponse(guardada);
    }
    public List<CuentaResponse> listarTodas() {
        return repository.findAll().stream()
                .map(this::toResponse)
                .toList();
    }
    public CuentaResponse buscarPorId(Long id) {
        Cuenta cuenta = repository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException(
                        "Cuenta no encontrada: " + id));
        return toResponse(cuenta);
    }
    public void eliminar(Long id) {
        repository.deleteById(id);
    }
    private CuentaResponse toResponse(Cuenta c) {
        return new CuentaResponse(
                c.getId(), c.getNumero(), c.getTitular(), c.getSaldo());
    }
}
/*@Service, ¿por qué no @Component?
Ambas anotaciones registran el bean de la misma forma técnica; @Service comunica intención: esta clase contiene
lógica de negocio. Es una convención que hace el código más legible para todo el equipo.*/