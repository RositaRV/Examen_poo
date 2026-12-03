package dao;

import conexion.ConexionBD;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.SQLIntegrityConstraintViolationException;
import java.util.ArrayList;
import java.util.List;
import model.Organizador;

public class OrganizadorMySQLDAO implements OrganizadorDAO {
    private static final String SQL_LISTAR =
            "SELECT codigo, nombre, correo FROM organizadores ORDER BY codigo";
    private static final String SQL_BUSCAR =
            "SELECT codigo, nombre, correo FROM organizadores WHERE codigo = ?";
    private static final String SQL_EXISTE =
            "SELECT COUNT(*) FROM organizadores WHERE codigo = ?";
    private static final String SQL_INSERTAR =
            "INSERT INTO organizadores (codigo, nombre, correo) VALUES (?, ?, ?)";

    private Organizador mapear(ResultSet rs) throws SQLException {
        return new Organizador(rs.getString("codigo"), rs.getString("nombre"), rs.getString("correo"));
    }

    @Override
    public List<Organizador> listarTodos() {
        List<Organizador> lista = new ArrayList<>();
        try (Connection cn = ConexionBD.obtenerConexion();
             PreparedStatement ps = cn.prepareStatement(SQL_LISTAR);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                lista.add(mapear(rs));
            }
            return lista;
        } catch (SQLException e) {
            throw new PersistenciaException("No se pudo consultar los organizadores.", e);
        }
    }

    @Override
    public Organizador buscarPorCodigo(String codigo) {
        try (Connection cn = ConexionBD.obtenerConexion();
             PreparedStatement ps = cn.prepareStatement(SQL_BUSCAR)) {
            ps.setString(1, codigo);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapear(rs);
                }
                return null;
            }
        } catch (SQLException e) {
            throw new PersistenciaException("No se pudo buscar el organizador " + codigo + ".", e);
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
            throw new PersistenciaException("No se pudo verificar el código del organizador.", e);
        }
    }

    @Override
    public void insertar(Organizador organizador) {
        try (Connection cn = ConexionBD.obtenerConexion();
             PreparedStatement ps = cn.prepareStatement(SQL_INSERTAR)) {
            ps.setString(1, organizador.getCodigo());
            ps.setString(2, organizador.getNombre());
            ps.setString(3, organizador.getCorreo());
            if (ps.executeUpdate() != 1) {
                throw new PersistenciaException("No se guardó el organizador.");
            }
        } catch (SQLIntegrityConstraintViolationException e) {
            throw new PersistenciaException("El organizador " + organizador.getCodigo() + " ya existe.", e);
        } catch (SQLException e) {
            throw new PersistenciaException("No se pudo registrar el organizador.", e);
        }
    }
}
