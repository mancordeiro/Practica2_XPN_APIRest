package es.udc.xpn.sgt.controller;

import es.udc.xpn.sgt.dto.ErrorDTO;
import es.udc.xpn.sgt.dto.TransaccionDTO;
import es.udc.xpn.sgt.service.SgtService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/transacciones")
@Tag(name = "Transacciones", description = "Consulta de compras de licencias")
public class TransaccionController {

    private final SgtService service;

    public TransaccionController(SgtService service) {
        this.service = service;
    }

    @GetMapping("/{numero}")
    @Operation(summary = "Consultar una transacción",
            description = "Devuelve usuario, juego, fecha de compra, importe pagado y horas jugadas de una transacción.")
    @ApiResponse(responseCode = "200", description = "Transacción encontrada",
            content = @Content(schema = @Schema(implementation = TransaccionDTO.class)))
    @ApiResponse(responseCode = "404", description = "La transacción no existe",
            content = @Content(schema = @Schema(implementation = ErrorDTO.class)))
    public TransaccionDTO obtener(
            @Parameter(description = "Número de transacción", example = "TX-1001") @PathVariable String numero) {
        return service.obtenerTransaccion(numero);
    }
}
