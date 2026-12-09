package cl.duoc.aulalab.dao;

import cl.duoc.aulalab.model.Institucion;

import java.util.List;



public interface InstitucionDAO {


    List<Institucion> obtenerTodas() throws PersistenciaException;


    boolean existeCodigo(String codigo) throws PersistenciaException;

    void insertar(Institucion institucion) throws PersistenciaException;
}
