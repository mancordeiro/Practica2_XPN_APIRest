package es.udc.xpn.sgt.controller;

import es.udc.xpn.sgt.dto.CompensacionDTO;
import es.udc.xpn.sgt.dto.ErrorDTO;
import es.udc.xpn.sgt.dto.HistorialCompensacionesDTO;
import es.udc.xpn.sgt.service.SgtService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.ArraySchema;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/usuarios")
@Tag(name = "Usuarios", description = "Historial de compensaciones de los usuarios")
public class UsuarioController {

    private final SgtService service;

    public UsuarioController(SgtService service) {
        this.service = service;
    }

    @GetMapping("/{username}/compensaciones/recuento")
    @Operation(summary = "Contar compensaciones recientes de un usuario",
            description = "Devuelve cuántas compensaciones se han concedido al usuario en los últimos N meses (12 por defecto).")
    @ApiResponse(responseCode = "200", description = "Recuento calculado",
            content = @Content(schema = @Schema(implementation = HistorialCompensacionesDTO.class)))
    @ApiResponse(responseCode = "404", description = "El usuario no existe",
            content = @Content(schema = @Schema(implementation = ErrorDTO.class)))
    @ApiResponse(responseCode = "422", description = "Número de meses no válido",
            content = @Content(schema = @Schema(implementation = ErrorDTO.class)))
    public HistorialCompensacionesDTO contar(
            @Parameter(description = "Nombre de usuario", example = "luis_pro") @PathVariable String username,
            @Parameter(description = "Meses hacia atrás", example = "12") @RequestParam(defaultValue = "12") int meses) {
        return service.contarCompensaciones(username, meses);
    }

    @GetMapping("/{username}/compensaciones")
    @Operation(summary = "Listar las compensaciones de un usuario",
            description = "Devuelve todas las compensaciones del usuario, de la más reciente a la más antigua.")
    @ApiResponse(responseCode = "200", description = "Lista de compensaciones",
            content = @Content(array = @ArraySchema(schema = @Schema(implementation = CompensacionDTO.class))))
    @ApiResponse(responseCode = "404", description = "El usuario no existe",
            content = @Content(schema = @Schema(implementation = ErrorDTO.class)))
    public List<CompensacionDTO> listar(
            @Parameter(description = "Nombre de usuario", example = "luis_pro") @PathVariable String username) {
        return service.listarCompensaciones(username);
    }
}
