package dao;

import java.util.List;
import model.EstadoReserva;
import model.ReservaIluminacion;

public interface ReservaDAO {
    List<ReservaIluminacion> listarTodas();

    boolean existeCodigo(String codigo);

    void insertar(ReservaIluminacion reserva);

    void actualizar(ReservaIluminacion reserva);

    void actualizarEstado(String codigo, EstadoReserva nuevoEstado);

    void eliminar(String codigo);
}
