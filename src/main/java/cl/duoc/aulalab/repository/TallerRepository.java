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


    public void registrar(ReservaTaller reserva, boolean institucionNueva)
            throws CodigoDuplicadoException, LimiteActivasException, PersistenciaException {
        if (reservaDAO.existeCodigo(reserva.getCodigo())) {
            throw new CodigoDuplicadoException("Ya existe una solicitud con el código " + reserva.getCodigo() + ".");
        }
        validarLimiteActivas(reserva);
        registrarInstitucionSiEsNueva(reserva.getInstitucion(), institucionNueva);
        reservaDAO.insertar(reserva);
    }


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
