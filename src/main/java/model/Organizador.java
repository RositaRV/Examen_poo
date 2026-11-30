package model;

public class Organizador {
    public static final int MAX_NOMBRE = 80;
    public static final int MAX_CORREO = 120;

    private final String codigo;
    private String nombre;
    private String correo;

    public Organizador(String codigo, String nombre, String correo) {
        this.codigo = validarCodigo(codigo);
        setNombre(nombre);
        setCorreo(correo);
    }

    public static String validarCodigo(String codigo) {
        if (codigo == null || codigo.trim().isEmpty()) {
            throw new ValidacionException("Falta código del organizador.");
        }
        String limpio = codigo.trim().toUpperCase();
        if (!limpio.startsWith("ENT-") || limpio.length() != 8) {
            throw new ValidacionException("Formato inválido. Ej: ENT-0000.");
        }
        return limpio;
    }

    public String getCodigo() {
        return codigo;
    }

    public String getNombre() {
        return nombre;
    }

    public String getCorreo() {
        return correo;
    }

    public void setNombre(String nombre) {
        if (nombre == null || nombre.trim().isEmpty()) {
            throw new ValidacionException("Falta nombre del organizador.");
        }
        String limpio = nombre.trim();
        if (limpio.length() > MAX_NOMBRE) {
            throw new ValidacionException("El nombre es muy largo (máximo " + MAX_NOMBRE + ").");
        }
        this.nombre = limpio;
    }

    public void setCorreo(String correo) {
        if (correo == null || correo.trim().isEmpty()) {
            throw new ValidacionException("Falta correo del organizador.");
        }
        String limpio = correo.trim().toLowerCase();
        if (!limpio.contains("@") || !limpio.contains(".") || limpio.length() > MAX_CORREO) {
            throw new ValidacionException("El correo no es válido.");
        }
        this.correo = limpio;
    }

    @Override
    public boolean equals(Object otro) {
        if (this == otro) {
            return true;
        }
        if (!(otro instanceof Organizador)) {
            return false;
        }
        Organizador organizador = (Organizador) otro;
        return codigo.equals(organizador.codigo);
    }

    @Override
    public int hashCode() {
        return codigo.hashCode();
    }

    @Override
    public String toString() {
        return codigo + " - " + nombre;
    }
}