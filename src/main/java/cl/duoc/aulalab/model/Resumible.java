package cl.duoc.aulalab.model;

/**
 * Contrato de negocio de las solicitudes que pueden describirse en un resumen.
 * No es la interfaz DAO: esta pertenece al acceso a datos.
 */
public interface Resumible {

    /** @return descripción de la solicitud con sus datos específicos. */
    String obtenerResumen();
}
