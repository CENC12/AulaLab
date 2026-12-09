package cl.duoc.aulalab.exception;

/**
 * Se lanza cuando se supera el máximo de solicitudes activas permitido por tipo (variante R3).
 */
public class LimiteActivasException extends ReglaNegocioException {

    private static final long serialVersionUID = 1L;

    public LimiteActivasException(String mensaje) {
        super(mensaje);
    }
}
