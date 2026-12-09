package es.udc.xpn.sgt.dto;

import io.swagger.v3.oas.annotations.media.Schema;

import java.math.BigDecimal;
import java.time.LocalDate;

@Schema(description = "Datos de una transacción (compra de una licencia)")
public record TransaccionDTO(
        @Schema(description = "Número de transacción", example = "TX-1001") String numero,
        @Schema(description = "Nombre de usuario del jugador que hizo la compra", example = "ana_gamer") String usuario,
        @Schema(description = "Correo electrónico del jugador", example = "ana@example.com") String emailUsuario,
        @Schema(description = "Identificador del juego", example = "G01") String juegoId,
        @Schema(description = "Título del juego", example = "Starfall Odyssey") String tituloJuego,
        @Schema(description = "Estudio desarrollador", example = "Nebula Forge") String estudio,
        @Schema(description = "Fecha de compra (yyyy-MM-dd)", example = "2026-12-04", type = "string", format = "date") LocalDate fechaCompra,
        @Schema(description = "Importe pagado en euros", example = "29.99") BigDecimal importePagado,
        @Schema(description = "Horas jugadas", example = "1.5") BigDecimal horasJugadas) {
}
