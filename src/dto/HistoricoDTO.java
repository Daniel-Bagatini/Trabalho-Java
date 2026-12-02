package dto;

import Vigilancia.Historico;
import Vigilancia.diaSemana;
import java.time.LocalDate;

/**
 * DTO (Data Transfer Object) do Historico: leva só os dados que a tela precisa
 * mostrar, sem expor a entidade (setters, validações e contador de ID).
 * É imutável: os campos são final e só existem getters.
 */
public class HistoricoDTO {

    private final int id;
    private final LocalDate data;
    private final String local;
    private final String ocorrencia;
    private final diaSemana diaDaSemana;

    // Copia os dados da entidade para o DTO
    public HistoricoDTO(Historico historico) {
        this.id = historico.getId();
        this.data = historico.getData();
        this.local = historico.getLocal();
        this.ocorrencia = historico.getOcorrencia();
        this.diaDaSemana = historico.getDiaSemana();
    }

    public int getId() {
        return id;
    }

    public LocalDate getData() {
        return data;
    }

    public String getLocal() {
        return local;
    }

    public String getOcorrencia() {
        return ocorrencia;
    }

    public diaSemana getDiaDaSemana() {
        return diaDaSemana;
    }

    // Mesmo texto que o Historico mostrava, para a tela não mudar
    @Override
    public String toString() {
        return "Historico ID: " + this.id + "\n"
                + "Data: " + this.data + " - " + this.diaDaSemana + "\n"
                + "Local: " + this.local + "\n"
                + "Ocorrencia: " + this.ocorrencia + "\n";
    }
}
