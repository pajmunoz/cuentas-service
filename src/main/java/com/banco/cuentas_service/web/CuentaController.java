package com.banco.cuentas_service.web;

import com.banco.cuentas_service.service.CuentaService;
import com.banco.cuentas_service.web.dto.CrearCuentaRequest;
import com.banco.cuentas_service.web.dto.CuentaResponse;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;
@RestController
@RequestMapping("/api/cuentas")
public class CuentaController {
    private final CuentaService service;
    public CuentaController(CuentaService service) {
        this.service = service;
    }
    @PostMapping
    public ResponseEntity<CuentaResponse> crear(
            @Valid @RequestBody CrearCuentaRequest request) {
        CuentaResponse creada = service.crear(request);
        return ResponseEntity.status(201).body(creada);
    }
    @GetMapping
    public List<CuentaResponse> listar() {
        return service.listarTodas();
    }
    @GetMapping("/{id}")
    public CuentaResponse obtener(@PathVariable Long id) {
        return service.buscarPorId(id);
    }
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable Long id) {
        service.eliminar(id);
        return ResponseEntity.noContent().build();
    }
}

/* @RequestMapping("/api/cuentas") — prefijo común de ruta para todos los métodos de esta clase.
• @PostMapping / @GetMapping / @DeleteMapping — atajos de @RequestMapping por verbo HTTP.
• @RequestBody — convierte el JSON recibido en el objeto CrearCuentaRequest.
• @Valid — activa las validaciones (@NotBlank, @PositiveOrZero) definidas en el DTO; si fallan, Spring responde
automáticamente con 400 Bad Request.
• @PathVariable — extrae el {id} de la URL.*/

/*Por qué no devolvemos la entidad Cuenta directamente
Si el controlador retornara Cuenta en lugar de CuentaResponse, cualquier campo que agregues a futuro a la
entidad (por ejemplo, datos internos de auditoría) se filtraría automáticamente en la API. Usar un DTO de respuesta
es la práctica recomendada: el contrato público de tu API queda desacoplado de tu modelo de persistencia.*/
