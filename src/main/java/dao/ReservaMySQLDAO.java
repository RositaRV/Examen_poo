package dao;

import conexion.ConexionBD;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.SQLIntegrityConstraintViolationException;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;
import model.EstadoReserva;
import model.FocoLED;
import model.Organizador;
import model.Proyector;
import model.ReservaIluminacion;

public class ReservaMySQLDAO implements ReservaDAO {
    private static final String SQL_LISTAR =
            "SELECT r.codigo, r.tipo, r.descripcion, r.cantidad_jornadas, r.estado, r.codigo_organizador, "
                    + "r.potencia_watts, r.montaje, r.resolucion, r.soporte, "
                    + "o.nombre AS nombre_organizador, o.correo AS correo_organizador "
                    + "FROM reservas_iluminacion r "
                    + "JOIN organizadores o ON o.codigo = r.codigo_organizador "
                    + "ORDER BY r.codigo";
    private static final String SQL_EXISTE =
            "SELECT COUNT(*) FROM reservas_iluminacion WHERE codigo = ?";
    private static final String SQL_INSERTAR =
            "INSERT INTO reservas_iluminacion (codigo, tipo, descripcion, cantidad_jornadas, estado, "
                    + "codigo_organizador, potencia_watts, montaje, resolucion, soporte) "
                    + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
    private static final String SQL_ACTUALIZAR =
            "UPDATE reservas_iluminacion SET tipo = ?, descripcion = ?, cantidad_jornadas = ?, "
                    + "codigo_organizador = ?, potencia_watts = ?, montaje = ?, resolucion = ?, soporte = ? "
                    + "WHERE codigo = ?";
    private static final String SQL_ACTUALIZAR_ESTADO =
            "UPDATE reservas_iluminacion SET estado = ? WHERE codigo = ?";
    private static final String SQL_ELIMINAR =
            "DELETE FROM reservas_iluminacion WHERE codigo = ?";

    private ReservaIluminacion mapear(ResultSet rs) throws SQLException {
        Organizador organizador = new Organizador(rs.getString("codigo_organizador"),
                rs.getString("nombre_organizador"), rs.getString("correo_organizador"));
        String codigo = rs.getString("codigo");
        String tipo = rs.getString("tipo");
        String descripcion = rs.getString("descripcion");
        int jornadas = rs.getInt("cantidad_jornadas");
        EstadoReserva estado = EstadoReserva.desdeEtiqueta(rs.getString("estado"));

        if (FocoLED.TIPO.equals(tipo)) {
            return new FocoLED(codigo, descripcion, jornadas, estado, organizador,
                    rs.getInt("potencia_watts"), rs.getString("montaje"));
        }
        if (Proyector.TIPO.equals(tipo)) {
            return new Proyector(codigo, descripcion, jornadas, estado, organizador,
                    rs.getString("resolucion"), rs.getString("soporte"));
        }
        throw new PersistenciaException("Tipo de reserva desconocido en la base de datos: " + tipo);
    }

    private void asignarSubtipo(PreparedStatement ps, ReservaIluminacion reserva, int inicio) throws SQLException {
        if (reserva instanceof FocoLED) {
            FocoLED foco = (FocoLED) reserva;
            ps.setInt(inicio, foco.getPotenciaWatts());
            ps.setString(inicio + 1, foco.getMontaje());
            ps.setNull(inicio + 2, Types.VARCHAR);
            ps.setNull(inicio + 3, Types.VARCHAR);
        } else if (reserva instanceof Proyector) {
            Proyector proyector = (Proyector) reserva;
            ps.setNull(inicio, Types.INTEGER);
            ps.setNull(inicio + 1, Types.VARCHAR);
            ps.setString(inicio + 2, proyector.getResolucion());
            ps.setString(inicio + 3, proyector.getSoporte());
        } else {
            throw new PersistenciaException("Tipo de reserva no admitido: " + reserva.getClass().getSimpleName());
        }
    }

    @Override
    public List<ReservaIluminacion> listarTodas() {
        List<ReservaIluminacion> lista = new ArrayList<>();
        try (Connection cn = ConexionBD.obtenerConexion();
             PreparedStatement ps = cn.prepareStatement(SQL_LISTAR);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                lista.add(mapear(rs));
            }
            return lista;
        } catch (SQLException e) {
            throw new PersistenciaException("No se pudo consultar las reservas.", e);
        }
    }

    @Override
    public boolean existeCodigo(String codigo) {
        try (Connection cn = ConexionBD.obtenerConexion();
             PreparedStatement ps = cn.prepareStatement(SQL_EXISTE)) {
            ps.setString(1, codigo);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() && rs.getInt(1) > 0;
            }
        } catch (SQLException e) {
            throw new PersistenciaException("No se pudo verificar el código de la reserva.", e);
        }
    }

    @Override
    public void insertar(ReservaIluminacion reserva) {
        try (Connection cn = ConexionBD.obtenerConexion();
             PreparedStatement ps = cn.prepareStatement(SQL_INSERTAR)) {
            ps.setString(1, reserva.getCodigo());
            ps.setString(2, reserva.getTipo());
            ps.setString(3, reserva.getDescripcion());
            ps.setInt(4, reserva.getCantidadJornadas());
            ps.setString(5, reserva.getEstado().getEtiqueta());
            ps.setString(6, reserva.getOrganizador().getCodigo());
            asignarSubtipo(ps, reserva, 7);
            if (ps.executeUpdate() != 1) {
                throw new PersistenciaException("No se guardó la reserva.");
            }
        } catch (SQLIntegrityConstraintViolationException e) {
            throw new PersistenciaException(mensajeIntegridad(e, reserva), e);
        } catch (SQLException e) {
            throw new PersistenciaException("No se pudo registrar la reserva " + reserva.getCodigo() + ".", e);
        }
    }

    @Override
    public void actualizar(ReservaIluminacion reserva) {
        try (Connection cn = ConexionBD.obtenerConexion();
             PreparedStatement ps = cn.prepareStatement(SQL_ACTUALIZAR)) {
            ps.setString(1, reserva.getTipo());
            ps.setString(2, reserva.getDescripcion());
            ps.setInt(3, reserva.getCantidadJornadas());
            ps.setString(4, reserva.getOrganizador().getCodigo());
            asignarSubtipo(ps, reserva, 5);
            ps.setString(9, reserva.getCodigo());
            if (ps.executeUpdate() == 0) {
                throw new PersistenciaException("La reserva " + reserva.getCodigo() + " no existe.");
            }
        } catch (SQLIntegrityConstraintViolationException e) {
            throw new PersistenciaException(mensajeIntegridad(e, reserva), e);
        } catch (SQLException e) {
            throw new PersistenciaException("No se pudo actualizar la reserva " + reserva.getCodigo() + ".", e);
        }
    }

    @Override
    public void actualizarEstado(String codigo, EstadoReserva nuevoEstado) {
        try (Connection cn = ConexionBD.obtenerConexion();
             PreparedStatement ps = cn.prepareStatement(SQL_ACTUALIZAR_ESTADO)) {
            ps.setString(1, nuevoEstado.getEtiqueta());
            ps.setString(2, codigo);
            if (ps.executeUpdate() == 0) {
                throw new PersistenciaException("La reserva " + codigo + " no existe.");
            }
        } catch (SQLException e) {
            throw new PersistenciaException("No se pudo cambiar el estado de la reserva " + codigo + ".", e);
        }
    }

    @Override
    public void eliminar(String codigo) {
        try (Connection cn = ConexionBD.obtenerConexion();
             PreparedStatement ps = cn.prepareStatement(SQL_ELIMINAR)) {
            ps.setString(1, codigo);
            if (ps.executeUpdate() == 0) {
                throw new PersistenciaException("La reserva " + codigo + " no existe.");
            }
        } catch (SQLException e) {
            throw new PersistenciaException("No se pudo eliminar la reserva " + codigo + ".", e);
        }
    }

        private String mensajeIntegridad(SQLIntegrityConstraintViolationException e, ReservaIluminacion reserva) {
            if (e.getErrorCode() == 1062) {
                return "El código " + reserva.getCodigo() + " ya existe.";
            }
            if (e.getErrorCode() == 1452) {
                return "El organizador " + reserva.getOrganizador().getCodigo() + " no existe.";
            }
            return "Los datos no cumplen las reglas de la base de datos.";
        }
    }
