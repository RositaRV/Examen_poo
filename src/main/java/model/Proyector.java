package model;

public class Proyector extends ReservaIluminacion {
    public static final String TIPO = "Proyector";
    public static final String RESOLUCION_HD = "HD";
    public static final String RESOLUCION_FULL_HD = "Full HD";
    public static final String SOPORTE_MESA = "Mesa";
    public static final String SOPORTE_TRIPODE = "Trípode";
    public static final int TARIFA_HD = 2000;
    public static final int TARIFA_FULL_HD = 3500;
    public static final int RECARGO_MESA = 0;
    public static final int RECARGO_TRIPODE = 500;

    private String resolucion;
    private String soporte;

    public Proyector(String codigo, String descripcion, int cantidadJornadas, Organizador organizador,
                     String resolucion, String soporte) {
        super(codigo, descripcion, cantidadJornadas, organizador);
        setResolucion(resolucion);
        setSoporte(soporte);
    }

    public Proyector(String codigo, String descripcion, int cantidadJornadas, EstadoReserva estado,
                     Organizador organizador, String resolucion, String soporte) {
        super(codigo, descripcion, cantidadJornadas, estado, organizador);
        setResolucion(resolucion);
        setSoporte(soporte);
    }

    public String getResolucion() {
        return resolucion;
    }

    public void setResolucion(String resolucion) {
        if (resolucion == null || resolucion.trim().isEmpty()) {
            throw new ValidacionException("Falta resolución.");
        }
        String limpia = resolucion.trim();
        if (limpia.equalsIgnoreCase(RESOLUCION_FULL_HD) || limpia.equalsIgnoreCase("FullHD")) {
            this.resolucion = RESOLUCION_FULL_HD;
        } else if (limpia.equalsIgnoreCase(RESOLUCION_HD)) {
            this.resolucion = RESOLUCION_HD;
        } else {
            throw new ValidacionException("La resolución debe ser HD o Full HD.");
        }
    }

    public String getSoporte() {
        return soporte;
    }

    public void setSoporte(String soporte) {
        if (soporte == null || soporte.trim().isEmpty()) {
            throw new ValidacionException("Falta soporte.");
        }
        String limpio = soporte.trim();
        if (limpio.equalsIgnoreCase(SOPORTE_MESA)) {
            this.soporte = SOPORTE_MESA;
        } else if (limpio.equalsIgnoreCase(SOPORTE_TRIPODE) || limpio.equalsIgnoreCase("Tripode")) {
            this.soporte = SOPORTE_TRIPODE;
        } else {
            throw new ValidacionException("El soporte debe ser Mesa o Trípode.");
        }
    }

    public int getTarifaResolucion() {
        if (RESOLUCION_FULL_HD.equals(resolucion)) {
            return TARIFA_FULL_HD;
        }
        return TARIFA_HD;
    }

    public int getRecargoSoporte() {
        if (SOPORTE_TRIPODE.equals(soporte)) {
            return RECARGO_TRIPODE;
        }
        return RECARGO_MESA;
    }

    @Override
    public String getTipo() {
        return TIPO;
    }

    @Override
    public int calcularValor() {
        return getCantidadJornadas() * (getTarifaResolucion() + getRecargoSoporte());
    }

    @Override
    public String obtenerResumen() {
        return getCodigo() + " | Proyector | " + getDescripcion() + " | " + getCantidadJornadas()
                + " jornada(s) x (" + formatearPesos(getTarifaResolucion()) + " " + resolucion
                + " + " + formatearPesos(getRecargoSoporte()) + " " + soporte + ") = " + getValorFormateado()
                + " | Organizador: " + getOrganizador().getNombre() + " | Estado: " + getEstado();
    }
}