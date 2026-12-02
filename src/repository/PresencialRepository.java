package repository;

import DAO.PresencialDAO;
import Vigilancia.Presencial;
import java.util.List;

public class PresencialRepository implements Repository<Presencial, String> {

    private final PresencialDAO presencialDAO;

    public PresencialRepository() {
        this(new PresencialDAO());
    }

    PresencialRepository(PresencialDAO presencialDAO) {
        this.presencialDAO = presencialDAO;
    }

    @Override
    public void salvar(Presencial presencial) {
        presencialDAO.salvar(presencial);
    }

    @Override
    public List<Presencial> buscarTodos() {
        return presencialDAO.buscarTodos();
    }

    public Presencial buscarPorCpfDoEnvolvido(String cpf) {
        return presencialDAO.buscarPorCpfDoEnvolvido(cpf);
    }

    @Override
    public Presencial buscarPorId(String cpf) {
        return presencialDAO.buscarPorId(cpf);
    }

    public boolean atualizar(Presencial presencial) {
        return presencialDAO.atualizar(presencial);
    }

    public boolean deletarPorCpfDoEnvolvido(String cpf) {
        return presencialDAO.deletarPorCpfDoEnvolvido(cpf);
    }
}
