package cl.duoc.aulalab.dao;

import cl.duoc.aulalab.model.ReservaTaller;

import java.util.List;

public interface ReservaDAO {

    List<ReservaTaller> obtenerTodas() throws PersistenciaException;

    boolean existeCodigo(String codigo) throws PersistenciaException;

    int contarActivas(String tipo, String codigoExcluido) throws PersistenciaException;

    void insertar(ReservaTaller reserva) throws PersistenciaException;

    void actualizar(ReservaTaller reserva) throws PersistenciaException;

    void eliminar(String codigo) throws PersistenciaException;
}
