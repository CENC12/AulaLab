package cl.duoc.aulalab.exception;
public class LimiteActivasException extends ReglaNegocioException {

    private static final long serialVersionUID = 1L;

    public LimiteActivasException(String mensaje) {
        super(mensaje);
    }
}
