package repository;

import DAO.HistoricoDAO;
import Vigilancia.Historico;
import Vigilancia.Vigilancia;
import java.util.List;

public class HistoricoRepository implements Repository<Historico, Integer> {

    private final HistoricoDAO historicoDAO;

    public HistoricoRepository() {
        this(new HistoricoDAO());
    }

    HistoricoRepository(HistoricoDAO historicoDAO) {
        this.historicoDAO = historicoDAO;
    }

    @Override
    public void salvar(Historico historico) {
        historicoDAO.salvar(historico);
    }

    public void salvarComOrigem(Vigilancia origem) {
        historicoDAO.salvarComOrigem(origem);
    }

    @Override
    public List<Historico> buscarTodos() {
        return historicoDAO.buscarTodos();
    }

    public List<Historico> buscarRemotos() {
        return historicoDAO.buscarRemotos();
    }

    public List<Historico> buscarPresenciais() {
        return historicoDAO.buscarPresenciais();
    }

    @Override
    public Historico buscarPorId(Integer identificador) {
        return historicoDAO.buscarPorId(identificador);
    }

    public boolean atualizar(Historico historico) {
        return historicoDAO.atualizar(historico);
    }

    public boolean deletarPorId(int id) {
        return historicoDAO.deletarPorId(id);
    }
}
