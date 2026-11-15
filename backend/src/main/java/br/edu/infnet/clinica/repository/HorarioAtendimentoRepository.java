package br.edu.infnet.clinica.repository;

import br.edu.infnet.clinica.entity.HorarioAtendimento;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Repository;
import java.util.Arrays;
import java.util.Comparator;
import java.util.List;

import static br.edu.infnet.clinica.repository.CsvUtil.*;

@Repository
public class HorarioAtendimentoRepository extends CsvRepository<HorarioAtendimento> {

    private final MedicoRepository medicoRepository;

    public HorarioAtendimentoRepository(@Value("${clinica.csv.diretorio}") String diretorio,
                                        MedicoRepository medicoRepository) {
        super(diretorio, "horarios.csv");
        this.medicoRepository = medicoRepository;
    }

    public List<HorarioAtendimento> findByMedicoId(Integer medicoId) {
        return filtrar(h -> h.getMedico().getId().equals(medicoId), Comparator.comparing(HorarioAtendimento::getInicio));
    }

    @Override protected String[] cabecalho() {
        return new String[]{"id", "medicoId", "inicio", "fim", "bloqueado"};
    }

    @Override protected List<String> paraLinha(HorarioAtendimento h) {
        return Arrays.asList(txt(h.getId()), txt(h.getMedico().getId()), txt(h.getInicio()), txt(h.getFim()),
                String.valueOf(h.isBloqueado()));
    }

    @Override protected HorarioAtendimento deLinha(List<String> c) {
        var medico = medicoRepository.findById(inteiro(c.get(1)))
                .orElseThrow(() -> new IllegalStateException("Medico " + c.get(1) + " inexistente no CSV."));
        return new HorarioAtendimento(inteiro(c.get(0)), medico, dataHora(c.get(2)), dataHora(c.get(3)),
                Boolean.parseBoolean(c.get(4)));
    }

    @Override protected Integer idDe(HorarioAtendimento h) { return h.getId(); }
    @Override protected void atribuirId(HorarioAtendimento h, Integer id) { h.setId(id); }
}
