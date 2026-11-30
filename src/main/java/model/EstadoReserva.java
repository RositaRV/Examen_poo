package model;

public enum EstadoReserva {

    PENDIENTE("Pendiente"),
    EN_PROCESO("En proceso"),
    FINALIZADA("Finalizada");

    private final String etiqueta;

    EstadoReserva(String etiqueta) {
        this.etiqueta = etiqueta;
    }

    public String getEtiqueta() {
        return etiqueta;
    }

    public EstadoReserva siguiente() {
        if (this == PENDIENTE) {
            return EN_PROCESO;
        } else if (this == EN_PROCESO) {
            return FINALIZADA;
        } else {
            throw new ValidacionException("La reserva ya esta finalizada.");
        }
    }


    public boolean esFinal() {
        return this == FINALIZADA;
    }

    public static EstadoReserva desdeEtiqueta(String etiqueta) {
        if (etiqueta != null) {
            for (EstadoReserva estado : values()) {
                if (estado.etiqueta.equalsIgnoreCase(etiqueta.trim())) {
                    return estado;
                }
            }
        }
        throw new ValidacionException("Estado desconocido: " + etiqueta);
    }

    @Override
    public String toString() {
        return etiqueta;
    }
}