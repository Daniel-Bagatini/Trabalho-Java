/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package comando.crud;

import DAO.DatabaseException;
import DAO.HistoricoDAO;
import comando.Comando;
import javax.swing.JOptionPane;

/**
 *
 * @author Daniel
 */
public class Read implements Comando {

    private final HistoricoDAO historicoDAO = new HistoricoDAO();

    @Override
    public void executar() {
        while (true) {
            int opcao = Entrada.lerOpcao("======Vizualizar Registros======"
                    + "\n1 - Remoto"
                    + "\n2 - Presencial"
                    + "\n3 - Remoto e presencial"
                    + "\n\n0 ou Cancelar - Retornar");

            try {
                switch (opcao) {
                    case 0:
                        JOptionPane.showMessageDialog(null, "Operação cancelada, retornando.");
                        return;
                    case 1:
                        Entrada.mostrarHistoricos("Registros remotos", historicoDAO.buscarRemotos());
                        break;
                    case 2:
                        Entrada.mostrarHistoricos("Registros presenciais", historicoDAO.buscarPresenciais());
                        break;
                    case 3:
                        Entrada.mostrarHistoricos("Todos os registros", historicoDAO.buscarTodos());
                        break;
                    default:
                        Entrada.erro("Opção inválida.");
                }
            } catch (DatabaseException e) {
                Entrada.erro(e.getMessage());
            }
        }
    }
}
