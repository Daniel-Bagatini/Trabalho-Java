package repository;

import DAO.PessoaDAO;
import Vigilancia.Pessoa;
import java.util.List;

public class PessoaRepository implements Repository<Pessoa, String> {

    private final PessoaDAO pessoaDAO;

    public PessoaRepository() {
        this(new PessoaDAO());
    }

    PessoaRepository(PessoaDAO pessoaDAO) {
        this.pessoaDAO = pessoaDAO;
    }

    @Override
    public void salvar(Pessoa pessoa) {
        pessoaDAO.salvar(pessoa);
    }

    @Override
    public List<Pessoa> buscarTodos() {
        return pessoaDAO.buscarTodos();
    }

    public Pessoa buscarPorCPF(String cpf) {
        return pessoaDAO.buscarPorCPF(cpf);
    }

    @Override
    public Pessoa buscarPorId(String cpf) {
        return pessoaDAO.buscarPorId(cpf);
    }

    public boolean atualizar(String cpfOriginal, Pessoa pessoaAtualizada) {
        return pessoaDAO.atualizar(cpfOriginal, pessoaAtualizada);
    }

    public boolean deletar(String cpf) {
        return pessoaDAO.deletar(cpf);
    }
}
