package es.udc.xpn.sgt.dto;

import io.swagger.v3.oas.annotations.media.Schema;

import java.time.LocalDateTime;

@Schema(description = "Incidencia técnica registrada en el SGT")
public record IncidenciaDTO(
        @Schema(description = "Código único de la incidencia", example = "INC-2026-4HD8WM") String codigo,
        @Schema(description = "Título del juego", example = "Abyss Runner") String tituloJuego,
        @Schema(description = "Estudio al que se traslada la incidencia (null si el juego no está en el catálogo)", example = "Deepwater Games") String estudio,
        @Schema(description = "Descripción del problema") String descripcion,
        @Schema(description = "Número de transacción relacionada") String numeroTransaccion,
        @Schema(description = "Fecha y hora de registro") LocalDateTime fechaRegistro) {
}
