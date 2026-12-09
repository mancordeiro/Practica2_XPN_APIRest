package es.udc.xpn.sgt.dto;

import es.udc.xpn.sgt.model.TipoCompensacion;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;

@Schema(description = "Datos para registrar una compensación")
public record CompensacionRequest(
        @Schema(description = "Número de la transacción compensada", example = "TX-1001", requiredMode = Schema.RequiredMode.REQUIRED)
        @NotBlank String numeroTransaccion,

        @Schema(description = "Usuario que recibe la compensación (debe ser el titular de la transacción)", example = "ana_gamer", requiredMode = Schema.RequiredMode.REQUIRED)
        @NotBlank String usuario,

        @Schema(description = "Tipo de compensación", example = "Reembolso total",
                allowableValues = {"Reembolso total", "Reembolso parcial", "Crédito en monedero"},
                requiredMode = Schema.RequiredMode.REQUIRED)
        @NotNull TipoCompensacion tipo,

        @Schema(description = "Importe en euros. No puede superar el importe pagado; en un reembolso total debe coincidir con él", example = "29.99", requiredMode = Schema.RequiredMode.REQUIRED)
        @NotNull @DecimalMin(value = "0.01", message = "El importe debe ser mayor que 0") BigDecimal importe,

        @Schema(description = "Justificación (opcional)", example = "Reembolso automático: menos de 14 días y menos de 2 horas jugadas")
        @Size(max = 1000) String justificacion) {
}
