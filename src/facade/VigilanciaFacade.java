package facade;

import Vigilancia.Dispositivos;
import Vigilancia.Historico;
import Vigilancia.Presencial;
import Vigilancia.Vigilancia;
import dto.HistoricoDTO;
import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;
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

    // As listagens devolvem DTO: a tela só lê, quem altera usa a entidade
    public List<HistoricoDTO> buscarHistoricos() {
        return paraDTO(historicoRepository.buscarTodos());
    }

    public List<HistoricoDTO> buscarHistoricosRemotos() {
        return paraDTO(historicoRepository.buscarRemotos());
    }

    public List<HistoricoDTO> buscarHistoricosPresenciais() {
        return paraDTO(historicoRepository.buscarPresenciais());
    }

    private List<HistoricoDTO> paraDTO(List<Historico> historicos) {
        return historicos.stream()
                .map(HistoricoDTO::new)
                .collect(Collectors.toList());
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
