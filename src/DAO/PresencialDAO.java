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
import Vigilancia.Presencial;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class PresencialDAO implements DAO<Presencial> {

    private static final String SELECT_BASE = "SELECT p.cpf, p.nome, pr.posto "
            + "FROM presencial pr JOIN pessoa p ON p.cpf = pr.cpf_pessoa";

    // C - Create (Salvar a pessoa e o registro presencial juntos)
    @Override
    public void salvar(Presencial presencial) {
        if (presencial == null) {
            throw new IllegalArgumentException("Registro presencial não pode ser nulo.");
        }
        if (presencial.getPessoa() == null) {
            throw new IllegalArgumentException("Registro presencial deve possuir uma pessoa vinculada.");
        }
        Pessoa pessoa = presencial.getPessoa();
        // MERGE: cadastra a pessoa ou atualiza os dados se o CPF ja existir
        String sqlPessoa = "MERGE INTO pessoa (cpf, nome) KEY (cpf) VALUES (?, ?)";
        String sqlPresencial = "INSERT INTO presencial (cpf_pessoa, posto) VALUES (?, ?)";
        try (Connection con = ConexaoH2.getConexao()) {
            con.setAutoCommit(false);
            try (PreparedStatement psPessoa = con.prepareStatement(sqlPessoa);
                 PreparedStatement psPresencial = con.prepareStatement(sqlPresencial)) {
                psPessoa.setString(1, pessoa.getCPF());
                psPessoa.setString(2, pessoa.getNome());
                psPessoa.executeUpdate();

                psPresencial.setString(1, pessoa.getCPF());
                psPresencial.setString(2, presencial.getPosto());
                psPresencial.executeUpdate();
                con.commit();
            } catch (SQLException e) {
                con.rollback();
                throw e;
            }
        } catch (SQLException e) {
            if (ConexaoH2.violouChaveDuplicada(e)) {
                throw new DatabaseException("Ja existe um registro presencial para o CPF: " + pessoa.getCPF(), e);
            }
            throw new DatabaseException("Erro ao salvar registro presencial: " + e.getMessage(), e);
        }
    }

    // R - Read (Buscar todos)
    @Override
    public List<Presencial> buscarTodos() {
        List<Presencial> lista = new ArrayList<>();
        try (Connection con = ConexaoH2.getConexao();
             PreparedStatement ps = con.prepareStatement(SELECT_BASE + " ORDER BY p.nome");
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                lista.add(montar(rs));
            }
        } catch (SQLException e) {
            throw new DatabaseException("Erro ao buscar registros presenciais: " + e.getMessage(), e);
        }
        return lista;
    }

    // R - Read (Buscar pelo CPF da pessoa que está dentro do registro)
    public Presencial buscarPorCpfDoEnvolvido(String cpf) {
        if (cpf == null || cpf.trim().isEmpty()) {
            return null;
        }
        try (Connection con = ConexaoH2.getConexao();
             PreparedStatement ps = con.prepareStatement(SELECT_BASE + " WHERE pr.cpf_pessoa = ?")) {
            ps.setString(1, cpf.trim());
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? montar(rs) : null;
            }
        } catch (SQLException e) {
            throw new DatabaseException("Erro ao buscar registro presencial: " + e.getMessage(), e);
        }
    }

    @Override
    public Presencial buscarPorId(Object identificador) {
        if (identificador == null) {
            return null;
        }
        return buscarPorCpfDoEnvolvido(identificador.toString());
    }

    // U - Update (Atualizar o posto e os dados da pessoa, sem trocar o CPF)
    public boolean atualizar(Presencial presencial) {
        if (presencial == null || presencial.getPessoa() == null) {
            throw new IllegalArgumentException("Registro presencial deve possuir uma pessoa vinculada.");
        }
        Pessoa pessoa = presencial.getPessoa();
        String sqlPessoa = "UPDATE pessoa SET nome = ? WHERE cpf = ?";
        String sqlPresencial = "UPDATE presencial SET posto = ? WHERE cpf_pessoa = ?";
        try (Connection con = ConexaoH2.getConexao()) {
            con.setAutoCommit(false);
            try (PreparedStatement psPessoa = con.prepareStatement(sqlPessoa);
                 PreparedStatement psPresencial = con.prepareStatement(sqlPresencial)) {
                psPessoa.setString(1, pessoa.getNome());
                psPessoa.setString(2, pessoa.getCPF());
                psPessoa.executeUpdate();

                psPresencial.setString(1, presencial.getPosto());
                psPresencial.setString(2, pessoa.getCPF());
                boolean atualizado = psPresencial.executeUpdate() > 0;
                con.commit();
                return atualizado;
            } catch (SQLException e) {
                con.rollback();
                throw e;
            }
        } catch (SQLException e) {
            throw new DatabaseException("Erro ao atualizar registro presencial: " + e.getMessage(), e);
        }
    }

    // D - Delete (Apagar o registro e os históricos dele; a pessoa continua cadastrada)
    public boolean deletarPorCpfDoEnvolvido(String cpf) {
        if (cpf == null || cpf.trim().isEmpty()) {
            throw new IllegalArgumentException("CPF não pode ser nulo ou vazio.");
        }
        String sqlHistoricos = "DELETE FROM historico WHERE id IN "
                + "(SELECT id_historico FROM vigilancia_historico WHERE cpf_pessoa = ?)";
        String sqlPresencial = "DELETE FROM presencial WHERE cpf_pessoa = ?";
        try (Connection con = ConexaoH2.getConexao()) {
            con.setAutoCommit(false);
            try (PreparedStatement psHist = con.prepareStatement(sqlHistoricos);
                 PreparedStatement psPres = con.prepareStatement(sqlPresencial)) {
                psHist.setString(1, cpf.trim());
                psHist.executeUpdate();
                psPres.setString(1, cpf.trim());
                boolean removido = psPres.executeUpdate() > 0;
                con.commit();
                return removido;
            } catch (SQLException e) {
                con.rollback();
                throw e;
            }
        } catch (SQLException e) {
            throw new DatabaseException("Erro ao deletar registro presencial: " + e.getMessage(), e);
        }
    }

    private Presencial montar(ResultSet rs) throws SQLException {
        Pessoa pessoa = new Pessoa(rs.getString("nome"), rs.getString("cpf"));
        return new Presencial(pessoa, rs.getString("posto"));
    }
}
