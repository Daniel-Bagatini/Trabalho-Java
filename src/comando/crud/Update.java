/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package comando.crud;

import DAO.DatabaseException;
import Vigilancia.Historico;
import comando.Comando;
import java.time.LocalDate;
import java.util.List;
import repository.HistoricoRepository;

/**
 *
 * @author Daniel
 */
public class Update implements Comando {

    private final HistoricoRepository historicoRepository = new HistoricoRepository();

    @Override
    public void executar() {
        try {
            List<Historico> historicos = historicoRepository.buscarTodos();
            if (historicos.isEmpty()) {
                Entrada.aviso("Nenhum registro cadastrado para editar.");
                return;
            }
            Integer id = Entrada.lerIdComLista("Editar registro",
                    "Digite o ID do histórico que deseja editar:", historicos);
            if (id == null) {
                return;
            }
            Historico historico = historicoRepository.buscarPorId(id);
            if (historico == null) {
                Entrada.erro("Histórico com o ID " + id + " não foi encontrado.");
                return;
            }

            int opcao = Entrada.lerOpcao("--- REGISTRO ENCONTRADO ---\n" + historico
                    + "\nO que você deseja alterar?"
                    + "\n1 - Data da ocorrência"
                    + "\n2 - Local da ocorrência"
                    + "\n3 - Descrição da ocorrência"
                    + "\n\n0 ou Cancelar - Retornar");

            switch (opcao) {
                case 0:
                    return;
                case 1:
                    LocalDate novaData = Entrada.lerData("Digite a nova data");
                    if (novaData == null) {
                        return;
                    }
                    historico.setData(novaData);
                    break;
                case 2:
                    String novoLocal = Entrada.lerTexto("Digite o novo local:");
                    if (novoLocal == null) {
                        return;
                    }
                    historico.setLocal(novoLocal);
                    break;
                case 3:
                    String novaDescricao = Entrada.lerTexto("Atenção: isso substituirá o texto completo da ocorrência."
                            + "\nDigite a nova descrição:");
                    if (novaDescricao == null) {
                        return;
                    }
                    historico.setOcorrencia(novaDescricao);
                    break;
                default:
                    Entrada.erro("Opção de edição inválida.");
                    return;
            }

            historicoRepository.atualizar(historico);
            Entrada.sucesso("Registro atualizado!\n\n" + historico);
        } catch (IllegalArgumentException | DatabaseException e) {
            Entrada.erro("Erro ao editar: " + e.getMessage());
        }
    }
}
