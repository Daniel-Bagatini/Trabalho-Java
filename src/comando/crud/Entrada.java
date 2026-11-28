package comando.crud;

import Vigilancia.Historico;
import java.awt.Dimension;
import java.awt.Font;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.format.ResolverStyle;
import java.util.List;
import javax.swing.JOptionPane;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;

/**
 * Leitura e validação das entradas das telas. Todos os métodos de leitura
 * retornam null quando o usuário clica em Cancelar.
 *
 * @author Daniel
 */
public final class Entrada {

    public static final DateTimeFormatter FORMATADOR =
            DateTimeFormatter.ofPattern("dd/MM/uuuu").withResolverStyle(ResolverStyle.STRICT);
    private static final LocalDate DATA_MINIMA = LocalDate.of(1943, 1, 1);

    private Entrada() {
    }

    // Lê um texto obrigatório
    public static String lerTexto(String mensagem) {
        while (true) {
            String valor = JOptionPane.showInputDialog(null, mensagem);
            if (valor == null) {
                return null;
            }
            if (!valor.trim().isEmpty()) {
                return valor.trim();
            }
            aviso("Você não pode enviar um campo vazio. Tente novamente.");
        }
    }

    // Lê um número inteiro dentro do intervalo [min, max]
    public static Integer lerInteiro(String mensagem, int min, int max) {
        while (true) {
            String valor = lerTexto(mensagem);
            if (valor == null) {
                return null;
            }
            try {
                int numero = Integer.parseInt(valor);
                if (numero >= min && numero <= max) {
                    return numero;
                }
                erro("O valor deve estar entre " + min + " e " + max + ".");
            } catch (NumberFormatException e) {
                erro("Digite um número inteiro válido.");
            }
        }
    }

    // Lê uma data dd/MM/yyyy entre 01/01/1943 e hoje
    public static LocalDate lerData(String mensagem) {
        while (true) {
            String valor = lerTexto(mensagem + " (Ex: 25/12/2024)");
            if (valor == null) {
                return null;
            }
            try {
                LocalDate data = LocalDate.parse(valor, FORMATADOR);
                LocalDate hoje = LocalDate.now();
                if (!data.isBefore(DATA_MINIMA) && !data.isAfter(hoje)) {
                    return data;
                }
                erro("A data deve ser entre " + DATA_MINIMA.format(FORMATADOR) + " e " + hoje.format(FORMATADOR) + "!");
            } catch (DateTimeParseException e) {
                erro("Formato de data inválido! Use o padrão dd/MM/yyyy.");
            }
        }
    }

    // Lê a opção de um menu; retorna 0 quando o usuário cancela
    public static int lerOpcao(String menu) {
        while (true) {
            String op = JOptionPane.showInputDialog(null, menu);
            if (op == null) {
                return 0;
            }
            if (op.trim().isEmpty()) {
                aviso("Você não pode enviar um campo vazio. Tente novamente.");
                continue;
            }
            try {
                return Integer.parseInt(op.trim());
            } catch (NumberFormatException e) {
                erro("Digite apenas o número da opção.");
            }
        }
    }

    // Mostra uma lista de históricos em uma área com rolagem
    public static void mostrarHistoricos(String titulo, List<Historico> historicos) {
        if (historicos.isEmpty()) {
            aviso("Nenhum registro encontrado.");
            return;
        }
        StringBuilder texto = new StringBuilder();
        for (Historico h : historicos) {
            texto.append(h).append("--------------------------------------------------\n");
        }
        JTextArea area = new JTextArea(texto.toString());
        area.setEditable(false);
        area.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 12));
        area.setCaretPosition(0);
        JScrollPane rolagem = new JScrollPane(area);
        rolagem.setPreferredSize(new Dimension(500, 350));
        JOptionPane.showMessageDialog(null, rolagem, titulo, JOptionPane.PLAIN_MESSAGE);
    }

    public static void aviso(String mensagem) {
        JOptionPane.showMessageDialog(null, mensagem, "Aviso", JOptionPane.WARNING_MESSAGE);
    }

    public static void erro(String mensagem) {
        JOptionPane.showMessageDialog(null, mensagem, "Erro", JOptionPane.ERROR_MESSAGE);
    }

    public static void sucesso(String mensagem) {
        JOptionPane.showMessageDialog(null, mensagem, "Sucesso", JOptionPane.INFORMATION_MESSAGE);
    }
}
