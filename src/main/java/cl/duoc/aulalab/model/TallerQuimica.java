package cl.duoc.aulalab.model;

import java.util.List;

/**
 * Taller de química.
 * <p>
 * Valor: sesiones × participantes × tarifa ($50 si el nivel es inicial, $150 si es avanzado).
 */
public class TallerQuimica extends ReservaTaller {

    public static final String TIPO = "TallerQuimica";
    public static final String NIVEL_INICIAL = "Inicial";
    public static final String NIVEL_AVANZADO = "Avanzado";
    public static final List<String> NIVELES = List.of(NIVEL_INICIAL, NIVEL_AVANZADO);

    public static final int PARTICIPANTES_MINIMOS = 1;
    public static final int PARTICIPANTES_MAXIMOS = 500;
    private static final double TARIFA_INICIAL = 50;
    private static final double TARIFA_AVANZADO = 150;

    private int participantes;
    private String nivel;

    public TallerQuimica(String codigo, String descripcion, int sesiones, Institucion institucion,
                         int participantes, String nivel) {
        super(codigo, descripcion, sesiones, institucion);
        setParticipantes(participantes);
        setNivel(nivel);
    }

    public int getParticipantes() {
        return participantes;
    }

    /** @param participantes entre 1 y 500. */
    public void setParticipantes(int participantes) {
        if (participantes < PARTICIPANTES_MINIMOS || participantes > PARTICIPANTES_MAXIMOS) {
            throw new IllegalArgumentException("Los participantes deben estar entre 1 y 500.");
        }
        this.participantes = participantes;
    }

    public String getNivel() {
        return nivel;
    }

    /** @param nivel Inicial o Avanzado. */
    public void setNivel(String nivel) {
        if (nivel == null || !NIVELES.contains(nivel)) {
            throw new IllegalArgumentException("El nivel debe ser Inicial o Avanzado.");
        }
        this.nivel = nivel;
    }

    @Override
    public String getTipo() {
        return TIPO;
    }

    @Override
    public double calcularValor() {
        double tarifa = NIVEL_AVANZADO.equals(nivel) ? TARIFA_AVANZADO : TARIFA_INICIAL;
        return getSesiones() * participantes * tarifa;
    }

    @Override
    public String obtenerResumen() {
        return resumenBase() + " · " + participantes + " participantes · nivel " + nivel.toLowerCase()
                + " · valor " + formatearValor(calcularValor());
    }
}
