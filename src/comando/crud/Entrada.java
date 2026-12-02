package comando.crud;

import dto.HistoricoDTO;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.Font;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.format.ResolverStyle;
import java.util.List;
import java.util.stream.Collectors;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.event.AncestorEvent;
import javax.swing.event.AncestorListener;

/**
 * 
 *
 * @author Daniel
 */
public final class Entrada {

    public static final DateTimeFormatter FORMATADOR
            = DateTimeFormatter.ofPattern("dd/MM/uuuu").withResolverStyle(ResolverStyle.STRICT);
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

    // Lê um CPF válido e devolve só os 11 dígitos (ex: 52998224725)
    public static String lerCpf(String mensagem) {
        while (true) {
            String valor = lerTexto(mensagem);
            if (valor == null) {
                return null;
            }
            if (cpfValido(valor)) {
                return valor.replaceAll("\\D", ""); // replaceAll serve para trocar caracteres, ent eu posso iserir com ou sem . ou -
            }
            erro("CPF inválido! Digite os 11 números, com ou sem pontos e traço.");
        }
    }

    //### esse trecho eu fiz com ia, nao consegui descobrir como fazer sem 
    // Confere o formato e os dois dígitos verificadores do CPF
    public static boolean cpfValido(String cpf) {
        if (cpf == null) {
            return false;
        }
        // Só pode ter números, pontos, traço e espaços
        if (!cpf.trim().matches("[\\d.\\-\\s]+")) {
            return false;
        }
        String n = cpf.replaceAll("\\D", "");
        // Precisa ter 11 dígitos e não pode ser tudo igual - essa verificacao completa com a de baixo, ja eh um modelo pronto.
        if (n.length() != 11 || n.matches("(\\d)\\1{10}")) {
            return false;
        }
        for (int pos = 9; pos <= 10; pos++) {
            int soma = 0;
            for (int i = 0; i < pos; i++) {
                soma += (n.charAt(i) - '0') * (pos + 1 - i);
            }

            //metodo de verificacao de um cpf peguei pronto --------------
            int resto = soma % 11;
            int digito = resto < 2 ? 0 : 11 - resto;
            if (digito != n.charAt(pos) - '0') {
                return false;
            }
            //-----------------------------------------------------------
        }
        return true;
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
    public static void mostrarHistoricos(String titulo, List<HistoricoDTO> historicos) {
        if (historicos.isEmpty()) {
            aviso("Nenhum registro encontrado.");
            return;
        }
        JOptionPane.showMessageDialog(null, listaComRolagem(historicos), titulo, JOptionPane.PLAIN_MESSAGE);
    }

    // Mostra a lista de históricos e, na mesma janela, a caixa para digitar o ID
    public static Integer lerIdComLista(String titulo, String mensagem, List<HistoricoDTO> historicos) {
        JTextField campo = new JTextField();
        // Coloca o cursor na caixa de texto assim que a janela abre
        campo.addAncestorListener(new AncestorListener() {
            @Override
            public void ancestorAdded(AncestorEvent e) {
                campo.requestFocusInWindow();
            }

            @Override
            public void ancestorRemoved(AncestorEvent e) {
            }

            @Override
            public void ancestorMoved(AncestorEvent e) {
            }
        });

        JPanel entrada = new JPanel(new BorderLayout(0, 5));
        entrada.add(new JLabel(mensagem), BorderLayout.NORTH);
        entrada.add(campo, BorderLayout.CENTER);

        JPanel painel = new JPanel(new BorderLayout(0, 10));
        painel.add(listaComRolagem(historicos), BorderLayout.CENTER);
        painel.add(entrada, BorderLayout.SOUTH);

        while (true) {
            int resposta = JOptionPane.showConfirmDialog(null, painel, titulo,
                    JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
            if (resposta != JOptionPane.OK_OPTION) {
                return null;
            }
            String valor = campo.getText().trim();
            if (valor.isEmpty()) {
                aviso("Você não pode enviar um campo vazio. Tente novamente.");
                continue;
            }
            try {
                int id = Integer.parseInt(valor);
                if (id >= 0) {
                    return id;
                }
                erro("O ID não pode ser negativo.");
            } catch (NumberFormatException e) {
                erro("Digite um número inteiro válido.");
            }
            campo.selectAll();
        }
    }

    // Monta a área de texto com rolagem usada pelas listas de históricos
    private static JScrollPane listaComRolagem(List<HistoricoDTO> historicos) {
        String texto = historicos.stream()
                .map(h -> h + "--------------------------------------------------\n")
                .collect(Collectors.joining());
        JTextArea area = new JTextArea(texto);
        area.setEditable(false);
        area.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 12));
        area.setCaretPosition(0);
        JScrollPane rolagem = new JScrollPane(area);
        rolagem.setPreferredSize(new Dimension(500, 350));
        return rolagem;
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
