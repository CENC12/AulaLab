package cl.duoc.aulalab.dao;

import cl.duoc.aulalab.model.ReservaTaller;

import java.util.List;

/**
 * Operaciones de almacenamiento de las solicitudes de taller.
 * <p>
 * Si una operación no puede completarse, debe lanzar PersistenciaException con un
 * mensaje que indique qué operación falló; la ventana muestra ese mensaje.
 */
public interface ReservaDAO {

    /**
     * @return todas las solicitudes almacenadas, cada una como objeto de su tipo
     *         (TallerQuimica o TallerRobotica), con su institución y todos sus datos.
     */
    List<ReservaTaller> obtenerTodas() throws PersistenciaException;

    /** @return true si ya existe una solicitud con ese código. */
    boolean existeCodigo(String codigo) throws PersistenciaException;

    /**
     * @param tipo            TallerQuimica o TallerRobotica.
     * @param codigoExcluido  código de una solicitud que no debe contarse (usa "" para no excluir).
     * @return cantidad de solicitudes del tipo que no están Finalizadas.
     */
    int contarActivas(String tipo, String codigoExcluido) throws PersistenciaException;

    /** Guarda una solicitud nueva con todos sus datos, incluidos los propios de su tipo. */
    void insertar(ReservaTaller reserva) throws PersistenciaException;

    /** Modifica todos los datos de la solicitud que tiene el mismo código. */
    void actualizar(ReservaTaller reserva) throws PersistenciaException;

    /** Elimina la solicitud con el código indicado. */
    void eliminar(String codigo) throws PersistenciaException;
}
