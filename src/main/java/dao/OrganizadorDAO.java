package dao;

import java.util.List;
import model.Organizador;

public interface OrganizadorDAO {
    List<Organizador> listarTodos();

    Organizador buscarPorCodigo(String codigo);

    boolean existeCodigo(String codigo);

    void insertar(Organizador organizador);
}
