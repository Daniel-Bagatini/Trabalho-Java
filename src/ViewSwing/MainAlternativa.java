package ViewSwing;

import comando.Administrador;
import comando.TrataMenu;
import comando.Usuario;
import comando.crud.Entrada;
import javax.swing.JOptionPane;

public class MainAlternativa {

    public static void main(String[] args) {

        while (true) {

            int opcao = Entrada.lerOpcao("Escolha seu usuario"
                    + "\n1 - ADMINISTRADOR"
                    + "\n2 - USUARIO EXTERNO"
                    + "\n\n0 ou Cancelar - Retornar");

            switch (opcao) {
                //para retornar
                case 0:
                    JOptionPane.showMessageDialog(null, "Operação cancelada, retornando.");
                    return;
                case 1:
                    TrataMenu.setComando(new Administrador());
                    break;
                case 2:
                    TrataMenu.setComando(new Usuario());
                    break;
                default:
                    Entrada.erro("Opção inválida.");
            }
        }
    }
}
