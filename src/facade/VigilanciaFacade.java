package facade;

import Vigilancia.Dispositivos;
import Vigilancia.Historico;
import Vigilancia.Presencial;
import Vigilancia.Vigilancia;
import java.time.LocalDate;
import java.util.List;
import repository.DispositivosRepository;
import repository.HistoricoRepository;
import repository.PresencialRepository;

public class VigilanciaFacade {

    private final DispositivosRepository dispositivosRepository = new DispositivosRepository();
    private final HistoricoRepository historicoRepository = new HistoricoRepository();
    private final PresencialRepository presencialRepository = new PresencialRepository();

    public Dispositivos buscarDispositivo(int id) {
        return dispositivosRepository.buscarPorIdDispositivo(id);
    }

    public void salvarDispositivo(Dispositivos dispositivo) {
        dispositivosRepository.salvar(dispositivo);
    }

    public Presencial buscarPresencialPorCpf(String cpf) {
        return presencialRepository.buscarPorCpfDoEnvolvido(cpf);
    }

    public void salvarPresencial(Presencial presencial) {
        presencialRepository.salvar(presencial);
    }

    public void registrarOcorrencia(Vigilancia origem, LocalDate data, String local, String ocorrencia) {
        origem.alertar(data, local, ocorrencia);
        historicoRepository.salvarComOrigem(origem);
    }

    public List<Historico> buscarHistoricos() {
        return historicoRepository.buscarTodos();
    }

    public List<Historico> buscarHistoricosRemotos() {
        return historicoRepository.buscarRemotos();
    }

    public List<Historico> buscarHistoricosPresenciais() {
        return historicoRepository.buscarPresenciais();
    }

    public Historico buscarHistoricoPorId(int id) {
        return historicoRepository.buscarPorId(id);
    }

    public boolean atualizarHistorico(Historico historico) {
        return historicoRepository.atualizar(historico);
    }

    public boolean deletarHistoricoPorId(int id) {
        return historicoRepository.deletarPorId(id);
    }
}
