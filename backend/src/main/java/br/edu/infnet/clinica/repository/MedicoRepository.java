package br.edu.infnet.clinica.repository;

import br.edu.infnet.clinica.entity.Especialidade;
import br.edu.infnet.clinica.entity.Medico;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Repository;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

import static br.edu.infnet.clinica.repository.CsvUtil.*;

/** A associacao N:N com Especialidade e gravada na coluna especialidadeIds (ids separados por ';'). */
@Repository
public class MedicoRepository extends CsvRepository<Medico> {

    private final EspecialidadeRepository especialidadeRepository;

    public MedicoRepository(@Value("${clinica.csv.diretorio}") String diretorio,
                            EspecialidadeRepository especialidadeRepository) {
        super(diretorio, "medicos.csv");
        this.especialidadeRepository = especialidadeRepository;
    }

    public Optional<Medico> findByEmail(String email) {
        return filtrar(m -> m.getEmail().equalsIgnoreCase(email), null).stream().findFirst();
    }

    public boolean existsByCrm(String crm, String ufCrm) {
        return !filtrar(m -> m.getCrm().equals(crm) && m.getUfCrm().equalsIgnoreCase(ufCrm), null).isEmpty();
    }

    public List<Medico> findByEspecialidadeId(Integer especialidadeId) {
        return filtrar(m -> m.getEspecialidades().stream().anyMatch(e -> e.getId().equals(especialidadeId)), null);
    }

    @Override protected String[] cabecalho() {
        return new String[]{"id", "nome", "email", "senhaHash", "crm", "ufCrm", "especialidadeIds"};
    }

    @Override protected List<String> paraLinha(Medico m) {
        String ids = m.getEspecialidades().stream().map(e -> e.getId().toString()).collect(Collectors.joining(";"));
        return Arrays.asList(txt(m.getId()), m.getNome(), m.getEmail(), m.getSenhaHash(), m.getCrm(), m.getUfCrm(), ids);
    }

    @Override protected Medico deLinha(List<String> c) {
        Medico m = new Medico(inteiro(c.get(0)), c.get(1), c.get(2), c.get(3), c.get(4), c.get(5));
        if (str(c.get(6)) != null) {
            for (String id : c.get(6).split(";")) {
                Especialidade e = especialidadeRepository.findById(Integer.valueOf(id))
                        .orElseThrow(() -> new IllegalStateException("Especialidade " + id + " inexistente no CSV."));
                m.adicionarEspecialidade(e);
            }
        }
        return m;
    }

    @Override protected Integer idDe(Medico m) { return m.getId(); }
    @Override protected void atribuirId(Medico m, Integer id) { m.setId(id); }
}
