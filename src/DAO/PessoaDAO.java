/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package DAO;

/**
 *
 * @author Daniel
 */
import Vigilancia.Pessoa;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class PessoaDAO implements DAO<Pessoa> {

    // C - Create (Salvar uma nova pessoa)
    @Override
    public void salvar(Pessoa pessoa) {
        if (pessoa == null) {
            throw new IllegalArgumentException("Pessoa não pode ser nula.");
        }
        if (buscarPorCPF(pessoa.getCPF()) != null) {
            throw new DatabaseException("Ja existe uma pessoa cadastrada com o CPF: " + pessoa.getCPF());
        }
        String sql = "INSERT INTO pessoa (cpf, nome) VALUES (?, ?)";
        try (Connection con = ConexaoH2.getConexao();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, pessoa.getCPF());
            ps.setString(2, pessoa.getNome());
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new DatabaseException("Erro ao salvar pessoa: " + e.getMessage(), e);
        }
    }

    // R - Read (Buscar todas as pessoas)
    @Override
    public List<Pessoa> buscarTodos() {
        List<Pessoa> pessoas = new ArrayList<>();
        String sql = "SELECT cpf, nome FROM pessoa ORDER BY nome";
        try (Connection con = ConexaoH2.getConexao();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                pessoas.add(montar(rs));
            }
        } catch (SQLException e) {
            throw new DatabaseException("Erro ao buscar pessoas: " + e.getMessage(), e);
        }
        return pessoas;
    }

    // Mantido para compatibilidade com chamadas anteriores
    public List<Pessoa> buscarTodas() {
        return buscarTodos();
    }

    // R - Read (Buscar uma pessoa específica pelo CPF)
    public Pessoa buscarPorCPF(String cpf) {
        if (cpf == null || cpf.trim().isEmpty()) {
            return null;
        }
        String sql = "SELECT cpf, nome FROM pessoa WHERE cpf = ?";
        try (Connection con = ConexaoH2.getConexao();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, cpf.trim());
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? montar(rs) : null; // Retorna null se não encontrar
            }
        } catch (SQLException e) {
            throw new DatabaseException("Erro ao buscar pessoa: " + e.getMessage(), e);
        }
    }

    @Override
    public Pessoa buscarPorId(Object identificador) {
        if (identificador == null) {
            return null;
        }
        return buscarPorCPF(identificador.toString());
    }

    // U - Update (Atualizar os dados de uma pessoa)
    public boolean atualizar(String cpfOriginal, Pessoa pessoaAtualizada) {
        if (cpfOriginal == null || cpfOriginal.trim().isEmpty()) {
            throw new IllegalArgumentException("CPF para atualização não pode ser nulo ou vazio.");
        }
        if (pessoaAtualizada == null) {
            throw new IllegalArgumentException("Dados da pessoa atualizada não podem ser nulos.");
        }
        String sql = "UPDATE pessoa SET cpf = ?, nome = ? WHERE cpf = ?";
        try (Connection con = ConexaoH2.getConexao();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, pessoaAtualizada.getCPF());
            ps.setString(2, pessoaAtualizada.getNome());
            ps.setString(3, cpfOriginal.trim());
            if (ps.executeUpdate() == 0) {
                throw new DatabaseException("Pessoa com CPF " + cpfOriginal + " não encontrada para atualização.");
            }
            return true;
        } catch (SQLException e) {
            throw new DatabaseException("Erro ao atualizar pessoa: " + e.getMessage(), e);
        }
    }

    // D - Delete (Apagar uma pessoa do sistema pelo CPF)
    public boolean deletar(String cpf) {
        if (cpf == null || cpf.trim().isEmpty()) {
            throw new IllegalArgumentException("CPF não pode ser nulo ou vazio.");
        }
        String sql = "DELETE FROM pessoa WHERE cpf = ?";
        try (Connection con = ConexaoH2.getConexao();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, cpf.trim());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            if (ConexaoH2.violouChaveEstrangeira(e)) {
                throw new DatabaseException("Não é possível apagar: a pessoa está vinculada a um registro presencial.", e);
            }
            throw new DatabaseException("Erro ao deletar pessoa: " + e.getMessage(), e);
        }
    }

    private Pessoa montar(ResultSet rs) throws SQLException {
        return new Pessoa(rs.getString("nome"), rs.getString("cpf"));
    }
}
