package es.udc.xpn.sgt.dto;

import es.udc.xpn.sgt.model.TipoCompensacion;
import io.swagger.v3.oas.annotations.media.Schema;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Schema(description = "Compensación registrada en el SGT")
public record CompensacionDTO(
        @Schema(description = "Código único de la compensación", example = "COMP-2026-7K3QZP") String codigo,
        @Schema(description = "Número de transacción", example = "TX-1001") String numeroTransaccion,
        @Schema(description = "Usuario", example = "ana_gamer") String usuario,
        @Schema(description = "Tipo de compensación", example = "Reembolso total") TipoCompensacion tipo,
        @Schema(description = "Importe en euros", example = "29.99") BigDecimal importe,
        @Schema(description = "Justificación") String justificacion,
        @Schema(description = "Fecha y hora de concesión") LocalDateTime fechaConcesion) {
}
