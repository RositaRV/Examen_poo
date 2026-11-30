package model;

public class FocoLED extends ReservaIluminacion {
    public static final String TIPO = "FocoLED";
    public static final String MONTAJE_BASICO = "Básico";
    public static final String MONTAJE_REFORZADO = "Reforzado";
    public static final int POTENCIA_MIN = 1;
    public static final int POTENCIA_MAX = 500;
    public static final int TARIFA_BASICO = 50;
    public static final int TARIFA_REFORZADO = 150;

    private int potenciaWatts;
    private String montaje;

    public FocoLED(String codigo, String descripcion, int cantidadJornadas, Organizador organizador,
                   int potenciaWatts, String montaje) {
        super(codigo, descripcion, cantidadJornadas, organizador);
        setPotenciaWatts(potenciaWatts);
        setMontaje(montaje);
    }

    public FocoLED(String codigo, String descripcion, int cantidadJornadas, EstadoReserva estado,
                   Organizador organizador, int potenciaWatts, String montaje) {
        super(codigo, descripcion, cantidadJornadas, estado, organizador);
        setPotenciaWatts(potenciaWatts);
        setMontaje(montaje);
    }

    public int getPotenciaWatts() {
        return potenciaWatts;
    }

    public void setPotenciaWatts(int potenciaWatts) {
        if (potenciaWatts < POTENCIA_MIN || potenciaWatts > POTENCIA_MAX) {
            throw new ValidacionException("La potencia debe estar entre " + POTENCIA_MIN + " y " + POTENCIA_MAX + " watts.");
        }
        this.potenciaWatts = potenciaWatts;
    }

    public String getMontaje() {
        return montaje;
    }

    public void setMontaje(String montaje) {
        if (montaje == null || montaje.trim().isEmpty()) {
            throw new ValidacionException("Falta montaje.");
        }
        String limpio = montaje.trim();
        if (limpio.equalsIgnoreCase(MONTAJE_BASICO) || limpio.equalsIgnoreCase("Basico")) {
            this.montaje = MONTAJE_BASICO;
        } else if (limpio.equalsIgnoreCase(MONTAJE_REFORZADO)) {
            this.montaje = MONTAJE_REFORZADO;
        } else {
            throw new ValidacionException("El montaje debe ser Básico o Reforzado.");
        }
    }

    public int getTarifaMontaje() {
        if (MONTAJE_REFORZADO.equals(montaje)) {
            return TARIFA_REFORZADO;
        }
        return TARIFA_BASICO;
    }

    @Override
    public String getTipo() {
        return TIPO;
    }

    @Override
    public int calcularValor() {
        return getCantidadJornadas() * potenciaWatts * getTarifaMontaje();
    }

    @Override
    public String obtenerResumen() {
        return getCodigo() + " | FocoLED | " + getDescripcion() + " | " + getCantidadJornadas()
                + " jornada(s) x " + potenciaWatts + " W x " + formatearPesos(getTarifaMontaje())
                + " (" + montaje + ") = " + getValorFormateado()
                + " | Organizador: " + getOrganizador().getNombre() + " | Estado: " + getEstado();
    }
}