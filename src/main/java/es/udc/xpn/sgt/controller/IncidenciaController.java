package es.udc.xpn.sgt.controller;

import es.udc.xpn.sgt.dto.ErrorDTO;
import es.udc.xpn.sgt.dto.IncidenciaDTO;
import es.udc.xpn.sgt.dto.IncidenciaRequest;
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
@RequestMapping("/api/incidencias")
@Tag(name = "Incidencias", description = "Registro de incidencias técnicas que se trasladan al estudio")
public class IncidenciaController {

    private final SgtService service;

    public IncidenciaController(SgtService service) {
        this.service = service;
    }

    @PostMapping
    @Operation(summary = "Registrar una incidencia técnica",
            description = "Registra la incidencia con el título del juego y la descripción del problema y devuelve su código único.")
    @ApiResponse(responseCode = "201", description = "Incidencia registrada; el cuerpo incluye el código",
            content = @Content(schema = @Schema(implementation = IncidenciaDTO.class)))
    @ApiResponse(responseCode = "400", description = "Cuerpo incompleto o mal formado",
            content = @Content(schema = @Schema(implementation = ErrorDTO.class)))
    public ResponseEntity<IncidenciaDTO> registrar(@Valid @RequestBody IncidenciaRequest request) {
        IncidenciaDTO creada = service.registrarIncidencia(request);
        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{codigo}").buildAndExpand(creada.codigo()).toUri();
        return ResponseEntity.created(location).body(creada);
    }

    @GetMapping("/{codigo}")
    @Operation(summary = "Consultar una incidencia por su código")
    @ApiResponse(responseCode = "200", description = "Incidencia encontrada",
            content = @Content(schema = @Schema(implementation = IncidenciaDTO.class)))
    @ApiResponse(responseCode = "404", description = "No existe",
            content = @Content(schema = @Schema(implementation = ErrorDTO.class)))
    public IncidenciaDTO obtener(
            @Parameter(description = "Código de la incidencia", example = "INC-2026-ABC234") @PathVariable String codigo) {
        return service.obtenerIncidencia(codigo);
    }
}
