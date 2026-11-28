package DAO;

/**
 *
 * @author Daniel
 */
import Vigilancia.Dispositivos;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class DispositivosDAO implements DAO<Dispositivos> {

    // C - Create (Salvar)
    @Override
    public void salvar(Dispositivos dispositivo) {
        if (dispositivo == null) {
            throw new IllegalArgumentException("Dispositivo não pode ser nulo.");
        }
        String sql = "INSERT INTO dispositivos (id_dispositivo, tipo_dispositivo, ligado) VALUES (?, ?, ?)";
        try (Connection con = ConexaoH2.getConexao();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, dispositivo.getIdDispositivo());
            ps.setString(2, dispositivo.getTipoDispositivo());
            ps.setBoolean(3, dispositivo.isLigado());
            ps.executeUpdate();
        } catch (SQLException e) {
            if (ConexaoH2.violouChaveDuplicada(e)) {
                throw new DatabaseException("Ja existe um dispositivo com o ID: " + dispositivo.getIdDispositivo(), e);
            }
            throw new DatabaseException("Erro ao salvar dispositivo: " + e.getMessage(), e);
        }
    }

    // R - Read (Buscar todos)
    @Override
    public List<Dispositivos> buscarTodos() {
        List<Dispositivos> dispositivos = new ArrayList<>();
        String sql = "SELECT id_dispositivo, tipo_dispositivo, ligado FROM dispositivos ORDER BY id_dispositivo";
        try (Connection con = ConexaoH2.getConexao();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                dispositivos.add(montar(rs));
            }
        } catch (SQLException e) {
            throw new DatabaseException("Erro ao buscar dispositivos: " + e.getMessage(), e);
        }
        return dispositivos;
    }

    // R - Read (Buscar por ID do Dispositivo)
    public Dispositivos buscarPorIdDispositivo(int idDispositivo) {
        if (idDispositivo < 0) {
            return null;
        }
        String sql = "SELECT id_dispositivo, tipo_dispositivo, ligado FROM dispositivos WHERE id_dispositivo = ?";
        try (Connection con = ConexaoH2.getConexao();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, idDispositivo);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? montar(rs) : null; // Retorna null se não encontrar
            }
        } catch (SQLException e) {
            throw new DatabaseException("Erro ao buscar dispositivo: " + e.getMessage(), e);
        }
    }

    @Override
    public Dispositivos buscarPorId(Object identificador) {
        if (identificador == null) {
            return null;
        }
        try {
            int id = Integer.parseInt(identificador.toString().trim());
            return buscarPorIdDispositivo(id);
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Identificador do dispositivo deve ser um número inteiro válido.");
        }
    }

    // U - Update (Atualizar tipo e estado do dispositivo)
    public boolean atualizar(Dispositivos dispositivo) {
        if (dispositivo == null) {
            throw new IllegalArgumentException("Dispositivo não pode ser nulo.");
        }
        String sql = "UPDATE dispositivos SET tipo_dispositivo = ?, ligado = ? WHERE id_dispositivo = ?";
        try (Connection con = ConexaoH2.getConexao();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, dispositivo.getTipoDispositivo());
            ps.setBoolean(2, dispositivo.isLigado());
            ps.setInt(3, dispositivo.getIdDispositivo());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new DatabaseException("Erro ao atualizar dispositivo: " + e.getMessage(), e);
        }
    }

    // D - Delete (Apagar dispositivo e os históricos registrados por ele)
    public boolean deletarPorId(int idDispositivo) {
        if (idDispositivo < 0) {
            throw new IllegalArgumentException("ID do dispositivo não pode ser negativo.");
        }
        String sqlHistoricos = "DELETE FROM historico WHERE id IN "
                + "(SELECT id_historico FROM vigilancia_historico WHERE id_dispositivo = ?)";
        String sqlDispositivo = "DELETE FROM dispositivos WHERE id_dispositivo = ?";
        try (Connection con = ConexaoH2.getConexao()) {
            con.setAutoCommit(false);
            try (PreparedStatement psHist = con.prepareStatement(sqlHistoricos);
                 PreparedStatement psDisp = con.prepareStatement(sqlDispositivo)) {
                psHist.setInt(1, idDispositivo);
                psHist.executeUpdate();
                psDisp.setInt(1, idDispositivo);
                boolean removido = psDisp.executeUpdate() > 0;
                con.commit();
                return removido;
            } catch (SQLException e) {
                con.rollback();
                throw e;
            }
        } catch (SQLException e) {
            throw new DatabaseException("Erro ao deletar dispositivo: " + e.getMessage(), e);
        }
    }

    private Dispositivos montar(ResultSet rs) throws SQLException {
        return new Dispositivos(rs.getString("tipo_dispositivo"), rs.getInt("id_dispositivo"), rs.getBoolean("ligado"));
    }
}
