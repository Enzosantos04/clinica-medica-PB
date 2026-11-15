package br.edu.infnet.clinica.repository;

import br.edu.infnet.clinica.entity.SolicitacaoExame;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Repository;
import java.util.Arrays;
import java.util.Comparator;
import java.util.List;

import static br.edu.infnet.clinica.repository.CsvUtil.*;

@Repository
public class SolicitacaoExameRepository extends CsvRepository<SolicitacaoExame> {

    private final ConsultaRepository consultaRepository;

    public SolicitacaoExameRepository(@Value("${clinica.csv.diretorio}") String diretorio,
                                      ConsultaRepository consultaRepository) {
        super(diretorio, "exames.csv");
        this.consultaRepository = consultaRepository;
    }

    public List<SolicitacaoExame> findByPacienteId(Integer pacienteId) {
        return filtrar(s -> s.getConsulta().getPaciente().getId().equals(pacienteId),
                Comparator.comparing(SolicitacaoExame::getSolicitadaEm).reversed());
    }

    @Override protected String[] cabecalho() {
        return new String[]{"id", "consultaId", "solicitadaEm", "nomeExame", "orientacoes"};
    }

    @Override protected List<String> paraLinha(SolicitacaoExame s) {
        return Arrays.asList(txt(s.getId()), txt(s.getConsulta().getId()), txt(s.getSolicitadaEm()), s.getNomeExame(),
                s.getOrientacoes());
    }

    @Override protected SolicitacaoExame deLinha(List<String> c) {
        return new SolicitacaoExame(inteiro(c.get(0)), consultaRepository.findById(inteiro(c.get(1))).orElseThrow(),
                dataHora(c.get(2)), c.get(3), str(c.get(4)));
    }

    @Override protected Integer idDe(SolicitacaoExame s) { return s.getId(); }
    @Override protected void atribuirId(SolicitacaoExame s, Integer id) { s.setId(id); }
}
