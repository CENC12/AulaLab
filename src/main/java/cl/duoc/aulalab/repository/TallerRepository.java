package cl.duoc.aulalab.repository;

import cl.duoc.aulalab.dao.InstitucionDAO;
import cl.duoc.aulalab.dao.PersistenciaException;
import cl.duoc.aulalab.dao.ReservaDAO;
import cl.duoc.aulalab.exception.CodigoDuplicadoException;
import cl.duoc.aulalab.exception.LimiteActivasException;
import cl.duoc.aulalab.model.Institucion;
import cl.duoc.aulalab.model.ReservaTaller;
import cl.duoc.aulalab.model.TallerQuimica;

import java.util.List;

/**
 * Centraliza las operaciones sobre instituciones y solicitudes.
 * <p>
 * Es la única clase con la que conversan los controladores. Depende de las interfaces
 * InstitucionDAO y ReservaDAO (inyectadas por constructor), nunca de su implementación concreta.
 * Aquí se aplican las reglas que necesitan consultar el almacenamiento: código duplicado y
 * máximo de solicitudes activas por tipo (variante R3).
 */
public class TallerRepository {

    public static final int MAXIMO_ACTIVAS_QUIMICA = 10;
    public static final int MAXIMO_ACTIVAS_ROBOTICA = 8;

    private final InstitucionDAO institucionDAO;
    private final ReservaDAO reservaDAO;

    public TallerRepository(InstitucionDAO institucionDAO, ReservaDAO reservaDAO) {
        this.institucionDAO = institucionDAO;
        this.reservaDAO = reservaDAO;
    }

    public List<ReservaTaller> obtenerTodas() throws PersistenciaException {
        return reservaDAO.obtenerTodas();
    }

    public List<Institucion> obtenerInstituciones() throws PersistenciaException {
        return institucionDAO.obtenerTodas();
    }

    /**
     * Registra una solicitud nueva. Si la institución es nueva, también la registra.
     * Todas las validaciones se hacen antes de guardar nada.
     */
    public void registrar(ReservaTaller reserva, boolean institucionNueva)
            throws CodigoDuplicadoException, LimiteActivasException, PersistenciaException {
        if (reservaDAO.existeCodigo(reserva.getCodigo())) {
            throw new CodigoDuplicadoException("Ya existe una solicitud con el código " + reserva.getCodigo() + ".");
        }
        validarLimiteActivas(reserva);
        registrarInstitucionSiEsNueva(reserva.getInstitucion(), institucionNueva);
        reservaDAO.insertar(reserva);
    }

    /**
     * Modifica una solicitud existente (el código no cambia). Si la institución es nueva,
     * también la registra.
     */
    public void actualizar(ReservaTaller reserva, boolean institucionNueva)
            throws CodigoDuplicadoException, LimiteActivasException, PersistenciaException {
        validarLimiteActivas(reserva);
        registrarInstitucionSiEsNueva(reserva.getInstitucion(), institucionNueva);
        reservaDAO.actualizar(reserva);
    }

    public void eliminar(String codigo) throws PersistenciaException {
        reservaDAO.eliminar(codigo);
    }

    // ---------------------------------------------------------------- apoyo

    /** Variante R3: máximo de solicitudes activas (no Finalizadas) por tipo. */
    private void validarLimiteActivas(ReservaTaller reserva) throws LimiteActivasException, PersistenciaException {
        if (!reserva.estaActiva()) {
            return;
        }
        int maximo = reserva instanceof TallerQuimica ? MAXIMO_ACTIVAS_QUIMICA : MAXIMO_ACTIVAS_ROBOTICA;
        int activas = reservaDAO.contarActivas(reserva.getTipo(), reserva.getCodigo());
        if (activas >= maximo) {
            throw new LimiteActivasException("No se puede guardar: ya hay " + activas + " solicitudes activas de tipo "
                    + reserva.getTipo() + " (máximo " + maximo + "). Finaliza alguna antes de continuar.");
        }
    }

    private void registrarInstitucionSiEsNueva(Institucion institucion, boolean esNueva)
            throws CodigoDuplicadoException, PersistenciaException {
        if (!esNueva) {
            return;
        }
        if (institucionDAO.existeCodigo(institucion.getCodigo())) {
            throw new CodigoDuplicadoException("Ya existe una institución con el código "
                    + institucion.getCodigo() + ".");
        }
        institucionDAO.insertar(institucion);
    }
}
