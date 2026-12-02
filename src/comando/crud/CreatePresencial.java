/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package comando.crud;

import DAO.DatabaseException;
import Vigilancia.Presencial;
import comando.Comando;
import java.time.LocalDate;
import repository.HistoricoRepository;
import repository.PresencialRepository;

/**
 *
 * @author Daniel
 */
public class CreatePresencial implements Comando {

    private final PresencialRepository presencialRepository = new PresencialRepository();
    private final HistoricoRepository historicoRepository = new HistoricoRepository();

    @Override
    public void executar() {
        LocalDate data = Entrada.lerData("Digite a data da ocorrência");
        if (data == null) {
            return;
        }
        String local = Entrada.lerTexto("Digite o local:");
        if (local == null) {
            return;
        }
        String ocorrencia = Entrada.lerTexto("Digite a ocorrência:");
        if (ocorrencia == null) {
            return;
        }
        String cpf = Entrada.lerCpf("CPF do guarda (Ex: 529.982.247-25):");
        if (cpf == null) {
            return;
        }

        try {
            // Se o guarda ja tem registro presencial, a ocorrência é vinculada a ele
            Presencial presencial = presencialRepository.buscarPorCpfDoEnvolvido(cpf);
            if (presencial != null) {
                Entrada.aviso("Guarda ja cadastrado: " + presencial.getPessoa().getNome()
                        + " - posto " + presencial.getPosto() + ". A ocorrência será vinculada a ele.");
            } else {
                String nome = Entrada.lerTexto("Nome do guarda:");
                if (nome == null) {
                    return;
                }
                String posto = Entrada.lerTexto("Posto de guarda:");
                if (posto == null) {
                    return;
                }
                presencial = new Presencial(nome, cpf, posto);
                presencialRepository.salvar(presencial);
            }

            // O alertar monta a ocorrência completa e gera o Historico
            presencial.alertar(data, local, ocorrencia);
            historicoRepository.salvarComOrigem(presencial);

            Entrada.sucesso("Ocorrência registrada com sucesso!\n\n" + presencial.getHistorico());
        } catch (IllegalArgumentException | DatabaseException e) {
            Entrada.erro("Erro ao registrar ocorrência presencial: " + e.getMessage());
        }
    }

}
