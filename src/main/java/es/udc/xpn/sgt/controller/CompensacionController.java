package es.udc.xpn.sgt.controller;

import es.udc.xpn.sgt.dto.CompensacionDTO;
import es.udc.xpn.sgt.dto.CompensacionRequest;
import es.udc.xpn.sgt.dto.ErrorDTO;
import es.udc.xpn.sgt.service.SgtService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;

@RestController
@RequestMapping("/api/compensaciones")
@Tag(name = "Compensaciones", description = "Registro y consulta de compensaciones (reembolsos y créditos)")
public class CompensacionController {

    private final SgtService service;

    public CompensacionController(SgtService service) {
        this.service = service;
    }

    @PostMapping
    @Operation(summary = "Registrar una compensación",
            description = "Registra un reembolso total, parcial o un crédito en monedero y devuelve el código único generado. "
                    + "El importe no puede superar el pagado y, en un reembolso total, debe coincidir con él.")
    @ApiResponse(responseCode = "201", description = "Compensación registrada; el cuerpo incluye el código",
            content = @Content(schema = @Schema(implementation = CompensacionDTO.class)))
    @ApiResponse(responseCode = "400", description = "Cuerpo incompleto o mal formado",
            content = @Content(schema = @Schema(implementation = ErrorDTO.class)))
    @ApiResponse(responseCode = "404", description = "La transacción o el usuario no existen",
            content = @Content(schema = @Schema(implementation = ErrorDTO.class)))
    @ApiResponse(responseCode = "422", description = "Se incumple una regla (importe, titularidad)",
            content = @Content(schema = @Schema(implementation = ErrorDTO.class)))
    public ResponseEntity<CompensacionDTO> registrar(@Valid @RequestBody CompensacionRequest request) {
        CompensacionDTO creada = service.registrarCompensacion(request);
        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{codigo}").buildAndExpand(creada.codigo()).toUri();
        return ResponseEntity.created(location).body(creada);
    }

    @GetMapping("/{codigo}")
    @Operation(summary = "Consultar una compensación por su código")
    @ApiResponse(responseCode = "200", description = "Compensación encontrada",
            content = @Content(schema = @Schema(implementation = CompensacionDTO.class)))
    @ApiResponse(responseCode = "404", description = "No existe",
            content = @Content(schema = @Schema(implementation = ErrorDTO.class)))
    public CompensacionDTO obtener(
            @Parameter(description = "Código de la compensación", example = "COMP-PREV-L1") @PathVariable String codigo) {
        return service.obtenerCompensacion(codigo);
    }
}
