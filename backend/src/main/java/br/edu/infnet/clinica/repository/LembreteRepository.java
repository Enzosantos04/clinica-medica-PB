package br.edu.infnet.clinica.repository;

import br.edu.infnet.clinica.entity.Lembrete;
import br.edu.infnet.clinica.entity.StatusLembrete;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Repository;
import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.Comparator;
import java.util.List;

import static br.edu.infnet.clinica.repository.CsvUtil.*;

@Repository
public class LembreteRepository extends CsvRepository<Lembrete> {

    private final ConsultaRepository consultaRepository;

    public LembreteRepository(@Value("${clinica.csv.diretorio}") String diretorio,
                              ConsultaRepository consultaRepository) {
        super(diretorio, "lembretes.csv");
        this.consultaRepository = consultaRepository;
    }

    public List<Lembrete> findPendentesAte(LocalDateTime limite) {
        return filtrar(l -> l.isPendente() && !l.getEnvioPrevisto().isAfter(limite),
                Comparator.comparing(Lembrete::getEnvioPrevisto));
    }

    public List<Lembrete> findByConsultaId(Integer consultaId) {
        return filtrar(l -> l.getConsulta().getId().equals(consultaId), null);
    }

    public List<Lembrete> findByPacienteId(Integer pacienteId) {
        return filtrar(l -> l.getConsulta().getPaciente().getId().equals(pacienteId),
                Comparator.comparing(Lembrete::getEnvioPrevisto).reversed());
    }

    @Override protected String[] cabecalho() {
        return new String[]{"id", "consultaId", "envioPrevisto", "enviadoEm", "canal", "status"};
    }

    @Override protected List<String> paraLinha(Lembrete l) {
        return Arrays.asList(txt(l.getId()), txt(l.getConsulta().getId()), txt(l.getEnvioPrevisto()),
                txt(l.getEnviadoEm()), l.getCanal(), l.getStatus().name());
    }

    @Override protected Lembrete deLinha(List<String> c) {
        return new Lembrete(inteiro(c.get(0)), consultaRepository.findById(inteiro(c.get(1))).orElseThrow(),
                dataHora(c.get(2)), dataHora(c.get(3)), c.get(4), StatusLembrete.valueOf(c.get(5)));
    }

    @Override protected Integer idDe(Lembrete l) { return l.getId(); }
    @Override protected void atribuirId(Lembrete l, Integer id) { l.setId(id); }
}
