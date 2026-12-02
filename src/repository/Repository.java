package repository;

import java.util.List;

public interface Repository<T, ID> {

    void salvar(T entidade);

    List<T> buscarTodos();

    T buscarPorId(ID identificador);
}
