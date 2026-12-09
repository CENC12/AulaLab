package cl.duoc.aulalab.exception;

/**
 * Se lanza cuando se intenta registrar un código que ya existe.
 */
public class CodigoDuplicadoException extends ReglaNegocioException {

    private static final long serialVersionUID = 1L;

    public CodigoDuplicadoException(String mensaje) {
        super(mensaje);
    }
}
