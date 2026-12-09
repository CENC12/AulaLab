package cl.duoc.aulalab.exception;

public class CodigoDuplicadoException extends ReglaNegocioException {

    private static final long serialVersionUID = 1L;

    public CodigoDuplicadoException(String mensaje) {
        super(mensaje);
    }
}
