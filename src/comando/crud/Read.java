/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package comando.crud;

import DAO.DatabaseException;
import comando.Comando;
import facade.VigilanciaFacade;
import javax.swing.JOptionPane;

/**
 *
 * @author Daniel
 */
public class Read implements Comando {

    private final VigilanciaFacade vigilanciaFacade = new VigilanciaFacade();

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
                        Entrada.mostrarHistoricos("Registros remotos", vigilanciaFacade.buscarHistoricosRemotos());
                        break;
                    case 2:
                        Entrada.mostrarHistoricos("Registros presenciais", vigilanciaFacade.buscarHistoricosPresenciais());
                        break;
                    case 3:
                        Entrada.mostrarHistoricos("Todos os registros", vigilanciaFacade.buscarHistoricos());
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
