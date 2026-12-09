package cl.duoc.aulalab.dao;

import cl.duoc.aulalab.model.Institucion;

import java.util.List;

/**
 * Operaciones de almacenamiento de las instituciones.
 * <p>
 * Si una operación no puede completarse, debe lanzar PersistenciaException con un
 * mensaje que indique qué operación falló.
 */
public interface InstitucionDAO {

    /** @return todas las instituciones almacenadas. */
    List<Institucion> obtenerTodas() throws PersistenciaException;

    /** @return true si ya existe una institución con ese código. */
    boolean existeCodigo(String codigo) throws PersistenciaException;

    /** Guarda una institución nueva. */
    void insertar(Institucion institucion) throws PersistenciaException;
}
