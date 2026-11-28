/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package comando;
import comando.TrataMenu;
import comando.crud.Create;
import comando.crud.Delete;
import comando.crud.Entrada;
import comando.crud.Read;
import comando.crud.Update;
import javax.swing.JOptionPane;

/**
 *
 * @author Daniel
 */
public class Administrador implements Comando {

    @Override
    public void executar() {
        System.out.println("Executando adiministrador");
        boolean senhaValida = false;
        String senha = "123";

        do {
            String se = JOptionPane.showInputDialog(null, "Digite a senha");

            //sai do while sem validar a senha
            if (se == null) {
                JOptionPane.showMessageDialog(null, "Operação cancelada, retornando.");
                break;
            }

            if (se.equals(senha)) {
                JOptionPane.showMessageDialog(null, "Acesso Concedido! Seja bem-vindo.");
                senhaValida = true; // Sai do laço while
            } else {
                // P
                JOptionPane.showMessageDialog(null, "Senha inválida! Tente novamente.",
                        "Erro de Autenticação",
                        JOptionPane.ERROR_MESSAGE
                );

            }
        } while (senhaValida == false);

        if (senhaValida == true) {

            while (true) {
                int opcao = Entrada.lerOpcao("======ADM======"
                        + "\n1 - Criar"
                        + "\n2 - Ver"
                        + "\n3 - Editar"
                        + "\n4 - Deletar"
                        + "\n\n0 ou Cancelar - Retornar");

                switch (opcao) {
                    case 0:
                        JOptionPane.showMessageDialog(null, "Operação cancelada, retornando.");
                        return;
                    case 1:
                        TrataMenu.setComando(new Create());
                        break;
                    case 2:
                        TrataMenu.setComando(new Read());
                        break;
                    case 3:
                        TrataMenu.setComando(new Update());
                        break;
                    case 4:
                        TrataMenu.setComando(new Delete());
                        break;
                    default:
                        Entrada.erro("Opção inválida.");
                }
            }
        }
    }

}
