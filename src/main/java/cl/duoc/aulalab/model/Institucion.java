package cl.duoc.aulalab.model;

import java.util.Objects;
import java.util.regex.Pattern;

public class Institucion {

    private static final Pattern PATRON_CODIGO = Pattern.compile("ENT-\\d{4}");
    private static final Pattern PATRON_CORREO = Pattern.compile("^[\\w.+-]+@[\\w-]+(\\.[\\w-]+)+$");

    private final String codigo;
    private String nombre;
    private String correo;

    public Institucion(String codigo, String nombre, String correo) {
        if (codigo == null || !PATRON_CODIGO.matcher(codigo.trim()).matches()) {
            throw new IllegalArgumentException(
                    "El código de la institución debe tener el formato ENT- y cuatro dígitos (ej. ENT-0001).");
        }
        this.codigo = codigo.trim();
        setNombre(nombre);
        setCorreo(correo);
    }

    public String getCodigo() {
        return codigo;
    }

    public String getNombre() {
        return nombre;
    }


    public void setNombre(String nombre) {
        if (nombre == null || nombre.isBlank()) {
            throw new IllegalArgumentException("El nombre de la institución no puede estar vacío.");
        }
        this.nombre = nombre.trim();
    }

    public String getCorreo() {
        return correo;
    }


    public void setCorreo(String correo) {
        if (correo == null || correo.isBlank()) {
            throw new IllegalArgumentException("El correo de la institución no puede estar vacío.");
        }
        if (!PATRON_CORREO.matcher(correo.trim()).matches()) {
            throw new IllegalArgumentException("El correo de la institución no tiene un formato válido.");
        }
        this.correo = correo.trim();
    }

    @Override
    public boolean equals(Object o) {
        return o instanceof Institucion otra && codigo.equals(otra.codigo);
    }

    @Override
    public int hashCode() {
        return Objects.hash(codigo);
    }


    @Override
    public String toString() {
        return codigo + " - " + nombre;
    }
}
