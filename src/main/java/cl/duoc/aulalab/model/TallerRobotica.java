package cl.duoc.aulalab.model;

import java.util.List;

/**
 * Taller de robótica.
 * <p>
 * Valor: sesiones × (tarifa del kit + recargo por modalidad).
 * Kit: básico $2.000, completo $3.500. Modalidad: guiada $0, autónoma $500.
 */
public class TallerRobotica extends ReservaTaller {

    public static final String TIPO = "TallerRobotica";
    public static final String KIT_BASICO = "Básico";
    public static final String KIT_COMPLETO = "Completo";
    public static final List<String> KITS = List.of(KIT_BASICO, KIT_COMPLETO);

    public static final String MODALIDAD_GUIADA = "Guiada";
    public static final String MODALIDAD_AUTONOMA = "Autónoma";
    public static final List<String> MODALIDADES = List.of(MODALIDAD_GUIADA, MODALIDAD_AUTONOMA);

    private static final double TARIFA_KIT_BASICO = 2000;
    private static final double TARIFA_KIT_COMPLETO = 3500;
    private static final double RECARGO_AUTONOMA = 500;

    private String kit;
    private String modalidad;

    public TallerRobotica(String codigo, String descripcion, int sesiones, Institucion institucion,
                          String kit, String modalidad) {
        super(codigo, descripcion, sesiones, institucion);
        setKit(kit);
        setModalidad(modalidad);
    }

    public String getKit() {
        return kit;
    }

    /** @param kit Básico o Completo. */
    public void setKit(String kit) {
        if (kit == null || !KITS.contains(kit)) {
            throw new IllegalArgumentException("El kit debe ser Básico o Completo.");
        }
        this.kit = kit;
    }

    public String getModalidad() {
        return modalidad;
    }

    /** @param modalidad Guiada o Autónoma. */
    public void setModalidad(String modalidad) {
        if (modalidad == null || !MODALIDADES.contains(modalidad)) {
            throw new IllegalArgumentException("La modalidad debe ser Guiada o Autónoma.");
        }
        this.modalidad = modalidad;
    }

    @Override
    public String getTipo() {
        return TIPO;
    }

    @Override
    public double calcularValor() {
        double tarifaKit = KIT_COMPLETO.equals(kit) ? TARIFA_KIT_COMPLETO : TARIFA_KIT_BASICO;
        double recargo = MODALIDAD_AUTONOMA.equals(modalidad) ? RECARGO_AUTONOMA : 0;
        return getSesiones() * (tarifaKit + recargo);
    }

    @Override
    public String obtenerResumen() {
        return resumenBase() + " · kit " + kit.toLowerCase() + " · modalidad " + modalidad.toLowerCase()
                + " · valor " + formatearValor(calcularValor());
    }
}
