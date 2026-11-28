/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package comando;

import javax.swing.JOptionPane;

/**
 *
 * @author 2025001594
 */
public class TrataMenu {
    public static void setComando(Comando comando){
        try {
            comando.executar();
        } catch (NumberFormatException e) {
            // evita que o programa pare se algum campo numerico receber texto
            JOptionPane.showMessageDialog(null, "Valor inválido! Digite apenas números.",
                    "Erro", JOptionPane.ERROR_MESSAGE);
        }
    }
    
}
