package DAO;

/**
 *
 * @author Daniel
 */
import Vigilancia.Dispositivos;
import Vigilancia.Historico;
import Vigilancia.Presencial;
import Vigilancia.Vigilancia;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class HistoricoDAO implements DAO<Historico> {

    private static final String SELECT_BASE = "SELECT h.id, h.data, h.local, h.ocorrencia FROM historico h";

    // C - Create (Salvar um histórico sem origem vinculada)
    @Override
    public void salvar(Historico historico) {
        if (historico == null) {
            throw new IllegalArgumentException("Histórico não pode ser nulo.");
        }
        try (Connection con = ConexaoH2.getConexao()) {
            inserir(con, historico);
        } catch (SQLException e) {
            throw new DatabaseException("Erro ao salvar histórico: " + e.getMessage(), e);
        }
    }

    // C - Create (Salvar o histórico gerado pelo alertar() e vincular ao dispositivo ou ao presencial)
    // O dispositivo / registro presencial precisa ja estar salvo no banco.
    public void salvarComOrigem(Vigilancia origem) {
        if (origem == null || origem.getHistorico() == null) {
            throw new IllegalArgumentException("A origem precisa ter um histórico gerado pelo alertar().");
        }
        String sqlVinculo = "INSERT INTO vigilancia_historico (id_historico, id_dispositivo, cpf_pessoa) VALUES (?, ?, ?)";
        try (Connection con = ConexaoH2.getConexao()) {
            con.setAutoCommit(false);
            try (PreparedStatement ps = con.prepareStatement(sqlVinculo)) {
                Historico historico = origem.getHistorico();
                inserir(con, historico);
                ps.setLong(1, historico.getId());
                if (origem instanceof Dispositivos d) {
                    ps.setInt(2, d.getIdDispositivo());
                    ps.setNull(3, java.sql.Types.VARCHAR);
                } else if (origem instanceof Presencial p) {
                    ps.setNull(2, java.sql.Types.INTEGER);
                    ps.setString(3, p.getPessoa().getCPF());
                } else {
                    throw new IllegalArgumentException("Tipo de vigilância desconhecido.");
                }
                ps.executeUpdate();
                con.commit();
            } catch (SQLException | RuntimeException e) {
                con.rollback();
                throw e;
            }
        } catch (SQLException e) {
            if (ConexaoH2.violouChaveEstrangeira(e)) {
                throw new DatabaseException("A origem do histórico ainda não foi salva no banco.", e);
            }
            throw new DatabaseException("Erro ao salvar histórico: " + e.getMessage(), e);
        }
    }

    // R - Read (Buscar todos)
    @Override
    public List<Historico> buscarTodos() {
        return buscarLista(SELECT_BASE + " ORDER BY h.id");
    }

    // R - Read (Somente históricos gerados por dispositivos)
    public List<Historico> buscarRemotos() {
        return buscarLista(SELECT_BASE + " JOIN vigilancia_historico vh ON vh.id_historico = h.id"
                + " WHERE vh.id_dispositivo IS NOT NULL ORDER BY h.id");
    }

    // R - Read (Somente históricos gerados por registros presenciais)
    public List<Historico> buscarPresenciais() {
        return buscarLista(SELECT_BASE + " JOIN vigilancia_historico vh ON vh.id_historico = h.id"
                + " WHERE vh.cpf_pessoa IS NOT NULL ORDER BY h.id");
    }

    // R - Read (Buscar por ID)
    public Historico buscarPorId(int id) {
        if (id < 0) {
            return null;
        }
        try (Connection con = ConexaoH2.getConexao();
             PreparedStatement ps = con.prepareStatement(SELECT_BASE + " WHERE h.id = ?")) {
            ps.setLong(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? montar(rs) : null;
            }
        } catch (SQLException e) {
            throw new DatabaseException("Erro ao buscar histórico: " + e.getMessage(), e);
        }
    }

    @Override
    public Historico buscarPorId(Object identificador) {
        if (identificador == null) {
            return null;
        }
        try {
            int id = Integer.parseInt(identificador.toString().trim());
            return buscarPorId(id);
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Identificador do histórico deve ser um número inteiro válido.");
        }
    }

    // U - Update (Atualizar data, local e ocorrência)
    public boolean atualizar(Historico historico) {
        if (historico == null) {
            throw new IllegalArgumentException("Histórico não pode ser nulo.");
        }
        String sql = "UPDATE historico SET data = ?, local = ?, ocorrencia = ? WHERE id = ?";
        try (Connection con = ConexaoH2.getConexao();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setObject(1, historico.getData());
            ps.setString(2, historico.getLocal());
            ps.setString(3, historico.getOcorrencia());
            ps.setLong(4, historico.getId());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new DatabaseException("Erro ao atualizar histórico: " + e.getMessage(), e);
        }
    }

    // D - Delete (Apagar histórico por ID; o vínculo em vigilancia_historico cai junto pelo CASCADE)
    public boolean deletarPorId(int id) {
        if (id < 0) {
            throw new IllegalArgumentException("ID do histórico não pode ser negativo.");
        }
        try (Connection con = ConexaoH2.getConexao();
             PreparedStatement ps = con.prepareStatement("DELETE FROM historico WHERE id = ?")) {
            ps.setLong(1, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new DatabaseException("Erro ao deletar histórico: " + e.getMessage(), e);
        }
    }

    // Insere o histórico e atualiza o objeto com o ID gerado pelo banco
    private void inserir(Connection con, Historico historico) throws SQLException {
        String sql = "INSERT INTO historico (data, local, ocorrencia) VALUES (?, ?, ?)";
        try (PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setObject(1, historico.getData());
            ps.setString(2, historico.getLocal());
            ps.setString(3, historico.getOcorrencia());
            ps.executeUpdate();
            try (ResultSet chaves = ps.getGeneratedKeys()) {
                if (chaves.next()) {
                    historico.setId((int) chaves.getLong(1));
                }
            }
        }
    }

    private List<Historico> buscarLista(String sql) {
        List<Historico> lista = new ArrayList<>();
        try (Connection con = ConexaoH2.getConexao();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                lista.add(montar(rs));
            }
        } catch (SQLException e) {
            throw new DatabaseException("Erro ao buscar históricos: " + e.getMessage(), e);
        }
        return lista;
    }

    private Historico montar(ResultSet rs) throws SQLException {
        return new Historico.HistoricoBuilder()
                .id((int) rs.getLong("id"))
                .data(rs.getObject("data", LocalDate.class))
                .local(rs.getString("local"))
                .ocorrencia(rs.getString("ocorrencia"))
                .build();
    }
}
