package br.edu.infnet.clinica.repository;

import br.edu.infnet.clinica.entity.Consulta;
import br.edu.infnet.clinica.entity.StatusConsulta;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Repository;
import java.util.*;

import static br.edu.infnet.clinica.repository.CsvUtil.*;

@Repository
public class ConsultaRepository extends CsvRepository<Consulta> {

    private final PacienteRepository pacienteRepository;
    private final HorarioAtendimentoRepository horarioRepository;
    private final EspecialidadeRepository especialidadeRepository;
    /** origem ainda nao resolvida durante a carga (retorno pode aparecer antes da origem). */
    private final Map<Integer, Integer> origemPendente = new HashMap<>();

    public ConsultaRepository(@Value("${clinica.csv.diretorio}") String diretorio,
                              PacienteRepository pacienteRepository,
                              HorarioAtendimentoRepository horarioRepository,
                              EspecialidadeRepository especialidadeRepository) {
        super(diretorio, "consultas.csv");
        this.pacienteRepository = pacienteRepository;
        this.horarioRepository = horarioRepository;
        this.especialidadeRepository = especialidadeRepository;
    }

    public List<Consulta> findByPacienteId(Integer pacienteId) {
        return filtrar(c -> c.getPaciente().getId().equals(pacienteId),
                Comparator.comparing((Consulta c) -> c.getHorario().getInicio()).reversed());
    }

    public List<Consulta> findByMedicoId(Integer medicoId) {
        return filtrar(c -> c.getMedico().getId().equals(medicoId),
                Comparator.comparing((Consulta c) -> c.getHorario().getInicio()));
    }

    /** Regra 3: existe consulta nao cancelada neste horario? */
    public boolean existsAtivaNoHorario(Integer horarioId) {
        return !filtrar(c -> c.getHorario().getId().equals(horarioId) && c.getStatus() != StatusConsulta.CANCELADA,
                null).isEmpty();
    }

    public boolean existsByPacienteIdAndMedicoId(Integer pacienteId, Integer medicoId) {
        return !filtrar(c -> c.getPaciente().getId().equals(pacienteId) && c.getMedico().getId().equals(medicoId),
                null).isEmpty();
    }

    @Override protected String[] cabecalho() {
        return new String[]{"id", "criadaEm", "status", "motivoCancelamento", "pacienteId", "horarioId",
                "especialidadeId", "consultaOrigemId"};
    }

    @Override protected List<String> paraLinha(Consulta c) {
        return Arrays.asList(txt(c.getId()), txt(c.getCriadaEm()), c.getStatus().name(), c.getMotivoCancelamento(),
                txt(c.getPaciente().getId()), txt(c.getHorario().getId()), txt(c.getEspecialidade().getId()),
                c.getConsultaOrigem() == null ? null : txt(c.getConsultaOrigem().getId()));
    }

    @Override protected Consulta deLinha(List<String> c) {
        Integer id = inteiro(c.get(0));
        Integer origemId = inteiro(c.get(7));
        Consulta origem = origemId == null ? null : registros.get(origemId);
        if (origemId != null && origem == null) {
            origemPendente.put(id, origemId);
        }
        return new Consulta(id, dataHora(c.get(1)), StatusConsulta.valueOf(c.get(2)), str(c.get(3)),
                pacienteRepository.findById(inteiro(c.get(4))).orElseThrow(),
                horarioRepository.findById(inteiro(c.get(5))).orElseThrow(),
                especialidadeRepository.findById(inteiro(c.get(6))).orElseThrow(),
                origem);
    }

    @Override protected void aposCarregar() {
        // Como os ids sao crescentes a origem sempre vem antes; mantido por seguranca.
        if (!origemPendente.isEmpty()) {
            throw new IllegalStateException("consultas.csv referencia consultas de origem inexistentes: " + origemPendente);
        }
    }

    @Override protected Integer idDe(Consulta c) { return c.getId(); }
    @Override protected void atribuirId(Consulta c, Integer id) { c.setId(id); }
}
