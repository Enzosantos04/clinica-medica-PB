package br.edu.infnet.clinica.repository;

import br.edu.infnet.clinica.entity.ItemReceita;
import br.edu.infnet.clinica.entity.Receita;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Repository;
import java.nio.file.Path;
import java.util.*;

import static br.edu.infnet.clinica.repository.CsvUtil.*;

/**
 * Persiste Receita em receitas.csv e, por composicao, seus itens em itens_receita.csv
 * (coluna receitaId). Os dois arquivos sao gravados juntos.
 */
@Repository
public class ReceitaRepository extends CsvRepository<Receita> {

    private static final String[] CABECALHO_ITENS = {"id", "receitaId", "medicamento", "dose", "viaAdministracao",
            "frequencia", "duracao", "orientacoes"};

    private final ConsultaRepository consultaRepository;
    private final Path arquivoItens;

    public ReceitaRepository(@Value("${clinica.csv.diretorio}") String diretorio,
                             ConsultaRepository consultaRepository) {
        super(diretorio, "receitas.csv");
        this.consultaRepository = consultaRepository;
        this.arquivoItens = Path.of(diretorio, "itens_receita.csv");
    }

    public List<Receita> findByPacienteId(Integer pacienteId) {
        return filtrar(r -> r.getConsulta().getPaciente().getId().equals(pacienteId),
                Comparator.comparing(Receita::getEmitidaEm).reversed());
    }

    @Override protected void aposCarregar() {
        for (List<String> c : CsvUtil.ler(arquivoItens)) {
            Receita receita = registros.get(inteiro(c.get(1)));
            if (receita == null) {
                throw new IllegalStateException("Item de receita orfao no CSV: " + c);
            }
            receita.adicionarItem(new ItemReceita(inteiro(c.get(0)), c.get(2), c.get(3), c.get(4), c.get(5),
                    c.get(6), str(c.get(7))));
        }
    }

    @Override protected synchronized void persistir() {
        int proximoItem = registros.values().stream().flatMap(r -> r.getItens().stream())
                .map(ItemReceita::getId).filter(Objects::nonNull).max(Integer::compare).orElse(0) + 1;
        List<List<String>> linhasItens = new ArrayList<>();
        for (Receita r : registros.values()) {
            for (ItemReceita i : r.getItens()) {
                if (i.getId() == null) i.setId(proximoItem++);
                linhasItens.add(Arrays.asList(txt(i.getId()), txt(r.getId()), i.getMedicamento(), i.getDose(),
                        i.getViaAdministracao(), i.getFrequencia(), i.getDuracao(), i.getOrientacoes()));
            }
        }
        super.persistir();
        CsvUtil.gravar(arquivoItens, CABECALHO_ITENS, linhasItens);
    }

    @Override protected String[] cabecalho() { return new String[]{"id", "consultaId", "emitidaEm", "observacoes"}; }

    @Override protected List<String> paraLinha(Receita r) {
        return Arrays.asList(txt(r.getId()), txt(r.getConsulta().getId()), txt(r.getEmitidaEm()), r.getObservacoes());
    }

    @Override protected Receita deLinha(List<String> c) {
        return new Receita(inteiro(c.get(0)), consultaRepository.findById(inteiro(c.get(1))).orElseThrow(),
                dataHora(c.get(2)), str(c.get(3)));
    }

    @Override protected Integer idDe(Receita r) { return r.getId(); }
    @Override protected void atribuirId(Receita r, Integer id) { r.setId(id); }
}
