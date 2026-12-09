package cl.duoc.aulalab.exception;

/**
 * Se lanza cuando una operación incumple una regla del negocio.
 * Su mensaje se muestra al usuario.
 */
public class ReglaNegocioException extends Exception {

    private static final long serialVersionUID = 1L;

    public ReglaNegocioException(String mensaje) {
        super(mensaje);
    }
}
