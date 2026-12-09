package es.udc.xpn.sgt.exception;

/** Peticion bien formada pero que incumple una regla de negocio. Se traduce en HTTP 422. */
public class ReglaNegocioException extends RuntimeException {
    public ReglaNegocioException(String mensaje) {
        super(mensaje);
    }
}
