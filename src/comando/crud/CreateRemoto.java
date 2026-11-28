/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package comando.crud;

import DAO.DatabaseException;
import DAO.DispositivosDAO;
import DAO.HistoricoDAO;
import Vigilancia.Dispositivos;
import comando.Comando;
import java.time.LocalDate;

/**
 *
 * @author Daniel
 */
public class CreateRemoto implements Comando {

    private final DispositivosDAO dispositivosDAO = new DispositivosDAO();
    private final HistoricoDAO historicoDAO = new HistoricoDAO();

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
        Integer id = Entrada.lerInteiro("ID do dispositivo:", 0, Integer.MAX_VALUE);
        if (id == null) {
            return;
        }

        try {
            // Se o dispositivo ja existe no banco, a ocorrência é vinculada a ele
            Dispositivos dispositivo = dispositivosDAO.buscarPorIdDispositivo(id);
            if (dispositivo != null) {
                Entrada.aviso("Dispositivo ja cadastrado: " + dispositivo.getTipoDispositivo()
                        + " (ID " + id + "). A ocorrência será vinculada a ele.");
            } else {
                String tipo = Entrada.lerTexto("Tipo do dispositivo (ex: Câmera, Sensor):");
                if (tipo == null) {
                    return;
                }
                dispositivo = new Dispositivos(tipo, id, true);
                dispositivosDAO.salvar(dispositivo);
            }

            // O alertar monta a ocorrência completa e gera o Historico
            dispositivo.alertar(data, local, ocorrencia);
            historicoDAO.salvarComOrigem(dispositivo);

            Entrada.sucesso("Ocorrência registrada com sucesso!\n\n" + dispositivo.getHistorico());
        } catch (IllegalArgumentException | DatabaseException e) {
            Entrada.erro("Erro ao registrar ocorrência remota: " + e.getMessage());
        }
    }

}
