package es.udc.xpn.sgt.dto;

import io.swagger.v3.oas.annotations.media.Schema;

import java.time.LocalDateTime;

@Schema(description = "Número de compensaciones concedidas a un usuario en un periodo")
public record HistorialCompensacionesDTO(
        @Schema(description = "Nombre de usuario", example = "luis_pro") String usuario,
        @Schema(description = "Meses hacia atrás que se han considerado", example = "12") int meses,
        @Schema(description = "Fecha desde la que se cuentan las compensaciones") LocalDateTime desde,
        @Schema(description = "Número de compensaciones concedidas en el periodo", example = "3") long numeroCompensaciones) {
}
