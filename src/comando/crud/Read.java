/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package comando.crud;

import DAO.DatabaseException;
import comando.Comando;
import dto.HistoricoDTO;
import facade.VigilanciaFacade;
import java.util.List;
import java.util.function.Predicate;
import java.util.stream.Collectors;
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
                    + "\n4 - Filtrar por local"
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
                    case 4:
                        filtrarPorLocal();
                        break;
                    default:
                        Entrada.erro("Opção inválida.");
                }
            } catch (DatabaseException e) {
                Entrada.erro(e.getMessage());
            }
        }
    }

    // Mostra só os históricos cujo local contém o texto digitado
    private void filtrarPorLocal() {
        String local = Entrada.lerTexto("Digite o local (ou parte dele):");
        if (local == null) {
            return;
        }

        // Predicate = função que recebe um Historico e devolve true/false
        Predicate<HistoricoDTO> noLocal = h -> h.getLocal().toLowerCase().contains(local.toLowerCase());

        List<HistoricoDTO> filtrados = vigilanciaFacade.buscarHistoricos().stream()
                .filter(noLocal)
                .collect(Collectors.toList());

        Entrada.mostrarHistoricos("Registros com local: " + local, filtrados);
    }
}
