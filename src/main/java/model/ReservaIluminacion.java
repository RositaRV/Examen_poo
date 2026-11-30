package model;

import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;

public abstract class ReservaIluminacion implements Resumible {
    public static final int JORNADAS_MIN = 1;
    public static final int JORNADAS_MAX = 100;
    public static final int MAX_DESCRIPCION = 150;

    private final String codigo;
    private String descripcion;
    private int cantidadJornadas;
    private EstadoReserva estado;
    private Organizador organizador;

    protected ReservaIluminacion(String codigo,
                                 String descripcion,
                                 int cantidadJornadas,
                                 Organizador organizador) {
        this(codigo, descripcion, cantidadJornadas, EstadoReserva.PENDIENTE, organizador);
    }

    protected ReservaIluminacion(String codigo,
                                 String descripcion,
                                 int cantidadJornadas,
                                 EstadoReserva estado,
                                 Organizador organizador) {
        this.codigo = validarCodigo(codigo);
        setDescripcion(descripcion);
        setCantidadJornadas(cantidadJornadas);
        if (estado == null) {
            throw new ValidacionException("Falta el estado.");
        }
        this.estado = estado;
        setOrganizador(organizador);
    }

    public static String validarCodigo(String codigo) {
        if (codigo == null || codigo.trim().isEmpty()) {
            throw new ValidacionException("Falta código de la reserva.");
        }
        String limpio = codigo.trim().toUpperCase();
        if (!limpio.startsWith("LUZ-") || limpio.length() != 8) {
            throw new ValidacionException("Formato invalido. EJ: LUZ-0000.");
        }
        return limpio;
    }

    public static String formatearPesos(int valor) {
        DecimalFormatSymbols simbolos = new DecimalFormatSymbols();
        simbolos.setGroupingSeparator('.');
        DecimalFormat formato = new DecimalFormat("#,##0", simbolos);
        return "$" + formato.format(valor);
    }

    public abstract String getTipo();

    public abstract int calcularValor();

    public void avanzarEstado() {
        this.estado = estado.siguiente();
    }

    public boolean estaFinalizada() {
        return estado.esFinal();
    }

    public String getValorFormateado() {
        return formatearPesos(calcularValor());
    }

    public String getCodigo() {
        return codigo;
    }

    public String getDescripcion() {
        return descripcion;
    }

    public void setDescripcion(String descripcion) {
        if (descripcion == null || descripcion.trim().isEmpty()) {
            throw new ValidacionException("Falta la descripción.");
        }
        String limpia = descripcion.trim();
        if (limpia.length() > MAX_DESCRIPCION) {
            throw new ValidacionException("La descripción es muy larga (máximo " + MAX_DESCRIPCION + ").");
        }
        this.descripcion = limpia;
    }

    public int getCantidadJornadas() {
        return cantidadJornadas;
    }

    public void setCantidadJornadas(int cantidadJornadas) {
        if (cantidadJornadas < JORNADAS_MIN || cantidadJornadas > JORNADAS_MAX) {
            throw new ValidacionException("Las jornadas deben ser entre " + JORNADAS_MIN + " y " + JORNADAS_MAX + ".");
        }
        this.cantidadJornadas = cantidadJornadas;
    }

    public EstadoReserva getEstado() {
        return estado;
    }

    public Organizador getOrganizador() {
        return organizador;
    }

    public void setOrganizador(Organizador organizador) {
        if (organizador == null) {
            throw new ValidacionException("Falta el organizador.");
        }
        this.organizador = organizador;
    }

    @Override
    public String toString() {
        return obtenerResumen();
    }
}