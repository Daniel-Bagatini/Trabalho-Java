package DAO;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;

/**
 *
 * @author Daniel
 */

public final class ConexaoH2 {

    private static final String URL = "jdbc:h2:./banco/vigilancia";
    private static final String USUARIO = "sa";
    private static final String SENHA = "";

    private static boolean schemaCriado = false;

    private ConexaoH2() {
    }

    public static Connection getConexao() {
        try {
            Connection conexao = DriverManager.getConnection(URL, USUARIO, SENHA);
            criarSchema(conexao);
            return conexao;
        } catch (SQLException e) {
            throw new DatabaseException("Erro ao conectar ao banco H2: " + e.getMessage(), e);
        }
    }

    private static synchronized void criarSchema(Connection conexao) {
        if (schemaCriado) {
            return;
        }
        try (InputStream in = ConexaoH2.class.getResourceAsStream("schema.sql");
             Statement st = conexao.createStatement()) {
            if (in == null) {
                throw new DatabaseException("Arquivo schema.sql não encontrado.");
            }
            String sql = new String(in.readAllBytes(), StandardCharsets.UTF_8);
            for (String comando : sql.split(";")) {
                if (!comando.isBlank()) {
                    st.execute(comando);
                }
            }
            schemaCriado = true;
        } catch (IOException | SQLException e) {
            throw new DatabaseException("Erro ao criar as tabelas do banco: " + e.getMessage(), e);
        }
    }

    // SQLState 23503: registro referenciado por chave estrangeira
    static boolean violouChaveEstrangeira(SQLException e) {
        return "23503".equals(e.getSQLState()) || "23506".equals(e.getSQLState());
    }

    // SQLState 23505: chave primaria ou UNIQUE duplicada
    static boolean violouChaveDuplicada(SQLException e) {
        return "23505".equals(e.getSQLState());
    }
}