/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package comando.crud;

import DAO.DatabaseException;
import DAO.HistoricoDAO;
import Vigilancia.Historico;
import comando.Comando;
import java.util.List;
import javax.swing.JOptionPane;

/**
 *
 * @author Daniel
 */
public class Delete implements Comando {

    private final HistoricoDAO historicoDAO = new HistoricoDAO();

    @Override
    public void executar() {
        try {
            List<Historico> historicos = historicoDAO.buscarTodos();
            if (historicos.isEmpty()) {
                Entrada.aviso("Nenhum histórico cadastrado para deletar.");
                return;
            }
            Entrada.mostrarHistoricos("Registros cadastrados", historicos);

            Integer id = Entrada.lerInteiro("Digite o ID do histórico que você deseja deletar:", 0, Integer.MAX_VALUE);
            if (id == null) {
                return;
            }
            Historico historico = historicoDAO.buscarPorId(id);
            if (historico == null) {
                Entrada.erro("Histórico com o ID " + id + " não foi encontrado.");
                return;
            }

            int confirmacao = JOptionPane.showConfirmDialog(null,
                    "Deseja mesmo deletar este registro?\n\n" + historico,
                    "Confirmar exclusão", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
            if (confirmacao != JOptionPane.YES_OPTION) {
                return;
            }

            // O dispositivo / guarda continua cadastrado; só o histórico é apagado
            if (historicoDAO.deletarPorId(id)) {
                Entrada.sucesso("Histórico deletado do sistema!");
            } else {
                Entrada.erro("Histórico com o ID " + id + " não foi encontrado no banco.");
            }
        } catch (IllegalArgumentException | DatabaseException e) {
            Entrada.erro("Erro ao deletar: " + e.getMessage());
        }
    }

}
