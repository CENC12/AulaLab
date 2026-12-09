package cl.duoc.aulalab.model;

import java.util.List;
import java.util.Locale;
import java.util.regex.Pattern;


public abstract class ReservaTaller implements Resumible {

    public static final int SESIONES_MINIMAS = 1;
    public static final int SESIONES_MAXIMAS = 100;

    public static final String ESTADO_PENDIENTE = "Pendiente";
    public static final String ESTADO_EN_PROCESO = "En proceso";
    public static final String ESTADO_FINALIZADA = "Finalizada";
    public static final List<String> ESTADOS =
            List.of(ESTADO_PENDIENTE, ESTADO_EN_PROCESO, ESTADO_FINALIZADA);


    public static final String TODOS = "Todos";

    private static final Pattern PATRON_CODIGO = Pattern.compile("LAB-\\d{4}");
    private static final Locale LOCALE_CL = Locale.forLanguageTag("es-CL");

    private final String codigo;
    private String descripcion;
    private int sesiones;
    private String estado;
    private Institucion institucion;

    protected ReservaTaller(String codigo, String descripcion, int sesiones, Institucion institucion) {
        if (codigo == null || !PATRON_CODIGO.matcher(codigo.trim()).matches()) {
            throw new IllegalArgumentException(
                    "El código debe tener el formato LAB- y cuatro dígitos (ej. LAB-0001).");
        }
        this.codigo = codigo.trim();
        setDescripcion(descripcion);
        setSesiones(sesiones);
        setInstitucion(institucion);
        this.estado = ESTADO_PENDIENTE;
    }

    public String getCodigo() {
        return codigo;
    }

    public String getDescripcion() {
        return descripcion;
    }


    public void setDescripcion(String descripcion) {
        if (descripcion == null || descripcion.isBlank()) {
            throw new IllegalArgumentException("La descripción no puede estar vacía.");
        }
        this.descripcion = descripcion.trim();
    }

    public int getSesiones() {
        return sesiones;
    }


    public void setSesiones(int sesiones) {
        if (sesiones < SESIONES_MINIMAS || sesiones > SESIONES_MAXIMAS) {
            throw new IllegalArgumentException("La cantidad de sesiones debe estar entre 1 y 100.");
        }
        this.sesiones = sesiones;
    }

    public String getEstado() {
        return estado;
    }


    public void setEstado(String estado) {
        if (estado == null || !ESTADOS.contains(estado)) {
            throw new IllegalArgumentException("El estado debe ser Pendiente, En proceso o Finalizada.");
        }
        this.estado = estado;
    }

    public Institucion getInstitucion() {
        return institucion;
    }


    public void setInstitucion(Institucion institucion) {
        if (institucion == null) {
            throw new IllegalArgumentException("La solicitud debe pertenecer a una institución.");
        }
        this.institucion = institucion;
    }


    public boolean estaActiva() {
        return !ESTADO_FINALIZADA.equals(estado);
    }


    public abstract String getTipo();


    public abstract double calcularValor();


    public boolean coincideConBusqueda(String texto) {
        if (texto == null || texto.isBlank()) {
            return true;
        }
        String buscado = texto.trim().toLowerCase();
        return codigo.toLowerCase().contains(buscado)
                || institucion.getNombre().toLowerCase().contains(buscado);
    }


    public boolean coincideConBusqueda(String texto, String tipo) {
        boolean tipoCoincide = tipo == null || TODOS.equals(tipo) || tipo.equals(getTipo());
        return tipoCoincide && coincideConBusqueda(texto);
    }


    protected String resumenBase() {
        return codigo + " · " + getTipo() + " · " + descripcion + " · " + sesiones + " sesiones · "
                + institucion.getNombre();
    }


    public static String formatearValor(double valor) {
        return String.format(LOCALE_CL, "$%,.0f", valor);
    }
}
