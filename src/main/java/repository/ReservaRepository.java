package repository;

import dao.OrganizadorDAO;
import dao.ReservaDAO;
import java.util.ArrayList;
import java.util.List;
import model.EstadoReserva;
import model.Organizador;
import model.ReservaIluminacion;
import model.ValidacionException;

public class ReservaRepository {
        private final ReservaDAO reservaDAO;
        private final OrganizadorDAO organizadorDAO;
        private final List<ReservaIluminacion> reservas = new ArrayList<>();
        private final List<Organizador> organizadores = new ArrayList<>();

        public ReservaRepository(ReservaDAO reservaDAO, OrganizadorDAO organizadorDAO) {
            if (reservaDAO == null || organizadorDAO == null) {
                throw new ValidacionException("El Repository necesita ambos DAO.");
            }
            this.reservaDAO = reservaDAO;
            this.organizadorDAO = organizadorDAO;
        }
        public void cargarDesdeBaseDatos() {
            List<Organizador> organizadoresBD = organizadorDAO.listarTodos();
            List<ReservaIluminacion> reservasBD = reservaDAO.listarTodas();
            organizadores.clear();
            organizadores.addAll(organizadoresBD);
            reservas.clear();
            reservas.addAll(reservasBD);
        }
    public List<ReservaIluminacion> obtenerReservas() {
        return new ArrayList<>(reservas);
    }

    public List<Organizador> obtenerOrganizadores() {
        return new ArrayList<>(organizadores);
    }

    public ReservaIluminacion buscarPorCodigo(String codigo) {
        if (codigo == null) {
            return null;
        }
        String buscado = codigo.trim().toUpperCase();
        for (ReservaIluminacion reserva : reservas) {
            if (reserva.getCodigo().equals(buscado)) {
                return reserva;
            }
        }
        return null;
    }
    public List<ReservaIluminacion> buscar(String texto) {
        if (texto == null || texto.trim().isEmpty()) {
            return obtenerReservas();
        }
        String filtro = texto.trim().toLowerCase();
        List<ReservaIluminacion> resultado = new ArrayList<>();
        for (ReservaIluminacion reserva : reservas) {
            boolean coincideCodigo = reserva.getCodigo().toLowerCase().contains(filtro);
            boolean coincideNombre = reserva.getOrganizador().getNombre().toLowerCase().contains(filtro);
            if (coincideCodigo || coincideNombre) {
                resultado.add(reserva);
            }
        }
        return resultado;
    }
    public List<ReservaIluminacion> buscar(Organizador organizador) {
        List<ReservaIluminacion> resultado = new ArrayList<>();
        if (organizador == null) {
            return resultado;
        }
        for (ReservaIluminacion reserva : reservas) {
            if (reserva.getOrganizador().equals(organizador)) {
                resultado.add(reserva);
            }
        }
        return resultado;
    }
    public Organizador buscarOrganizador(String codigo) {
        if (codigo == null) {
            return null;
        }
        String buscado = codigo.trim().toUpperCase();
        for (Organizador organizador : organizadores) {
            if (organizador.getCodigo().equals(buscado)) {
                return organizador;
            }
        }
        return null;
    }
    public void registrarOrganizador(Organizador nuevo) {
        if (nuevo == null) {
            throw new ValidacionException("Faltan los datos del organizador.");
        }
        if (buscarOrganizador(nuevo.getCodigo()) != null || organizadorDAO.existeCodigo(nuevo.getCodigo())) {
            throw new ValidacionException("El organizador " + nuevo.getCodigo() + " ya existe.");
        }
        organizadorDAO.insertar(nuevo);
        organizadores.add(nuevo);
    }
    public void registrar(ReservaIluminacion nueva) {
        if (nueva == null) {
            throw new ValidacionException("Faltan los datos de la reserva.");
        }
        if (nueva.getEstado() != EstadoReserva.PENDIENTE) {
            throw new ValidacionException("Una reserva nueva debe partir en Pendiente.");
        }
        if (buscarPorCodigo(nueva.getCodigo()) != null || reservaDAO.existeCodigo(nueva.getCodigo())) {
            throw new ValidacionException("El código " + nueva.getCodigo() + " ya existe.");
        }
        validarOrganizadorRegistrado(nueva.getOrganizador());
        reservaDAO.insertar(nueva);
        reservas.add(nueva);
    }

    public void actualizar(ReservaIluminacion editada) {
        if (editada == null) {
            throw new ValidacionException("Faltan los datos de la reserva.");
        }
        ReservaIluminacion actual = obtenerExistente(editada.getCodigo());
        validarModificable(actual, "editar");
        if (editada.getEstado() != actual.getEstado()) {
            throw new ValidacionException("El estado solo cambia con Avanzar estado.");
        }
        validarOrganizadorRegistrado(editada.getOrganizador());
        reservaDAO.actualizar(editada);
        reservas.set(reservas.indexOf(actual), editada);
    }
    public EstadoReserva avanzarEstado(String codigo) {
        ReservaIluminacion actual = obtenerExistente(codigo);
        if (actual.estaFinalizada()) {
            throw new ValidacionException("La reserva " + actual.getCodigo() + " ya está finalizada.");
        }
        EstadoReserva siguiente = actual.getEstado().siguiente();
        reservaDAO.actualizarEstado(actual.getCodigo(), siguiente);
        actual.avanzarEstado();
        return actual.getEstado();
    }

    public void eliminar(String codigo) {
        ReservaIluminacion actual = obtenerExistente(codigo);
        validarModificable(actual, "eliminar");
        reservaDAO.eliminar(actual.getCodigo());
        reservas.remove(actual);
    }
    public boolean puedeModificarse(ReservaIluminacion reserva) {
        return reserva != null && !reserva.estaFinalizada();
    }

    public int calcularTotal() {
        int total = 0;
        for (ReservaIluminacion reserva : reservas) {
            total += reserva.calcularValor();
        }
        return total;
    }
    private ReservaIluminacion obtenerExistente(String codigo) {
        ReservaIluminacion reserva = buscarPorCodigo(codigo);
        if (reserva == null) {
            throw new ValidacionException("La reserva " + codigo + " no existe.");
        }
        return reserva;
    }

    private void validarModificable(ReservaIluminacion reserva, String accion) {
        if (reserva.estaFinalizada()) {
            throw new ValidacionException("La reserva " + reserva.getCodigo()
                    + " está finalizada, no se puede " + accion + ".");
        }
    }

    private void validarOrganizadorRegistrado(Organizador organizador) {
        if (organizador == null || buscarOrganizador(organizador.getCodigo()) == null) {
            throw new ValidacionException("El organizador no está registrado.");
        }
    }
}
