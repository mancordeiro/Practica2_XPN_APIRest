package es.udc.xpn.sgt.model;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;

/**
 * Tipos de compensacion. En JSON se usan las mismas etiquetas que en el
 * formulario de Bonita ("Reembolso total", ...), aunque tambien se aceptan
 * los nombres del enum (REEMBOLSO_TOTAL, ...).
 */
public enum TipoCompensacion {

    REEMBOLSO_TOTAL("Reembolso total"),
    REEMBOLSO_PARCIAL("Reembolso parcial"),
    CREDITO_MONEDERO("Crédito en monedero");

    private final String etiqueta;

    TipoCompensacion(String etiqueta) {
        this.etiqueta = etiqueta;
    }

    @JsonValue
    public String getEtiqueta() {
        return etiqueta;
    }

    @JsonCreator
    public static TipoCompensacion fromString(String valor) {
        if (valor == null) {
            return null;
        }
        String v = valor.trim();
        for (TipoCompensacion t : values()) {
            if (t.etiqueta.equalsIgnoreCase(v) || t.name().equalsIgnoreCase(v)
                    || t.etiqueta.replace("é", "e").equalsIgnoreCase(v)) {
                return t;
            }
        }
        throw new IllegalArgumentException("Tipo de compensación no válido: " + valor
                + ". Valores admitidos: 'Reembolso total', 'Reembolso parcial', 'Crédito en monedero'");
    }
}
