package br.edu.infnet.clinica.repository;

import br.edu.infnet.clinica.entity.Especialidade;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public class EspecialidadeRepository extends CsvRepository<Especialidade> {

    public EspecialidadeRepository(@Value("${clinica.csv.diretorio}") String diretorio) {
        super(diretorio, "especialidades.csv");
    }

    public boolean existsByNome(String nome) {
        return filtrar(e -> e.getNome().equalsIgnoreCase(nome.trim()), null).size() > 0;
    }

    @Override protected String[] cabecalho() { return new String[]{"id", "nome"}; }
    @Override protected List<String> paraLinha(Especialidade e) { return List.of(e.getId().toString(), e.getNome()); }
    @Override protected Especialidade deLinha(List<String> c) { return new Especialidade(CsvUtil.inteiro(c.get(0)), c.get(1)); }
    @Override protected Integer idDe(Especialidade e) { return e.getId(); }
    @Override protected void atribuirId(Especialidade e, Integer id) { e.setId(id); }
}
