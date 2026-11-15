package br.edu.infnet.clinica.repository;

import br.edu.infnet.clinica.entity.AnotacaoMedica;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Repository;
import java.util.Arrays;
import java.util.Comparator;
import java.util.List;

import static br.edu.infnet.clinica.repository.CsvUtil.*;

@Repository
public class AnotacaoMedicaRepository extends CsvRepository<AnotacaoMedica> {

    private final ConsultaRepository consultaRepository;

    public AnotacaoMedicaRepository(@Value("${clinica.csv.diretorio}") String diretorio,
                                    ConsultaRepository consultaRepository) {
        super(diretorio, "anotacoes.csv");
        this.consultaRepository = consultaRepository;
    }

    public List<AnotacaoMedica> findByPacienteId(Integer pacienteId) {
        return filtrar(a -> a.getConsulta().getPaciente().getId().equals(pacienteId),
                Comparator.comparing(AnotacaoMedica::getRegistradaEm).reversed());
    }

    @Override protected String[] cabecalho() { return new String[]{"id", "consultaId", "registradaEm", "conteudo"}; }

    @Override protected List<String> paraLinha(AnotacaoMedica a) {
        return Arrays.asList(txt(a.getId()), txt(a.getConsulta().getId()), txt(a.getRegistradaEm()), a.getConteudo());
    }

    @Override protected AnotacaoMedica deLinha(List<String> c) {
        return new AnotacaoMedica(inteiro(c.get(0)), consultaRepository.findById(inteiro(c.get(1))).orElseThrow(),
                dataHora(c.get(2)), c.get(3));
    }

    @Override protected Integer idDe(AnotacaoMedica a) { return a.getId(); }
    @Override protected void atribuirId(AnotacaoMedica a, Integer id) { a.setId(id); }
}
