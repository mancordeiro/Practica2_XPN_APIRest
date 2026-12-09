package es.udc.xpn.sgt.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

@Schema(description = "Datos para registrar una incidencia técnica")
public record IncidenciaRequest(
        @Schema(description = "Título del juego afectado", example = "Abyss Runner", requiredMode = Schema.RequiredMode.REQUIRED)
        @NotBlank @Size(max = 150) String tituloJuego,

        @Schema(description = "Descripción del problema. Si se omite se registra 'Sin descripción'", example = "El juego se cierra al cargar el nivel 3")
        @Size(max = 2000) String descripcion,

        @Schema(description = "Número de transacción relacionada (opcional)", example = "TX-1004")
        @Size(max = 30) String numeroTransaccion) {
}
