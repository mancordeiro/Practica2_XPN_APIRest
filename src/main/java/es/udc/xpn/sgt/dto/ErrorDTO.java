package es.udc.xpn.sgt.dto;

import io.swagger.v3.oas.annotations.media.Schema;

import java.time.LocalDateTime;

@Schema(description = "Respuesta de error")
public record ErrorDTO(
        @Schema(description = "Código HTTP", example = "404") int status,
        @Schema(description = "Tipo de error", example = "Not Found") String error,
        @Schema(description = "Mensaje descriptivo", example = "No existe la transacción TX-9999") String mensaje,
        @Schema(description = "Instante del error") LocalDateTime timestamp) {
}
