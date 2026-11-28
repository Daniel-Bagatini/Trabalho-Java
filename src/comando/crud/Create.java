/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package comando.crud;

import comando.Comando;
import comando.TrataMenu;
import javax.swing.JOptionPane;

/**
 *
 * @author Daniel
 */
public class Create implements Comando {

    @Override
    public void executar() {

        while (true) {
            int opcao = Entrada.lerOpcao("Tipo de regitro de ocorrencia"
                    + "\n1 - Remota"
                    + "\n2 - Presencial"
                    + "\n\n0 ou Cancelar - Retornar");

            switch (opcao) {
                case 0:
                    JOptionPane.showMessageDialog(null, "Operação cancelada, retornando.");
                    return;
                case 1:
                    TrataMenu.setComando(new CreateRemoto());
                    break;
                case 2:
                    TrataMenu.setComando(new CreatePresencial());
                    break;
                default:
                    Entrada.erro("Opção inválida.");
            }
        }
    }
}
