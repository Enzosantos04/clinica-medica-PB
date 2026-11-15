package br.edu.infnet.clinica.repository;

import jakarta.annotation.PostConstruct;
import java.nio.file.Path;
import java.util.*;
import java.util.function.Predicate;
import java.util.stream.Stream;

/**
 * Repositorio generico persistido em CSV. Os registros ficam em memoria (cache) e o
 * arquivo inteiro e regravado a cada alteracao. Associacoes sao gravadas como ids e
 * resolvidas na carga pelos repositorios das entidades relacionadas.
 */
public abstract class CsvRepository<T> {

    private final Path arquivo;
    protected final Map<Integer, T> registros = new LinkedHashMap<>();
    private int proximoId = 1;

    protected CsvRepository(String diretorio, String nomeArquivo) {
        this.arquivo = Path.of(diretorio, nomeArquivo);
    }

    protected abstract String[] cabecalho();
    protected abstract List<String> paraLinha(T entidade);
    protected abstract T deLinha(List<String> campos);
    protected abstract Integer idDe(T entidade);
    protected abstract void atribuirId(T entidade, Integer id);

    @PostConstruct
    public synchronized void carregar() {
        registros.clear();
        for (List<String> campos : CsvUtil.ler(arquivo)) {
            T entidade = deLinha(campos);
            registros.put(idDe(entidade), entidade);
        }
        proximoId = registros.keySet().stream().max(Integer::compare).orElse(0) + 1;
        aposCarregar();
    }

    /** Gancho para subclasses carregarem dados complementares (ex.: itens da receita). */
    protected void aposCarregar() {
    }

    public synchronized T save(T entidade) {
        if (idDe(entidade) == null) {
            atribuirId(entidade, proximoId++);
        }
        registros.put(idDe(entidade), entidade);
        persistir();
        return entidade;
    }

    public synchronized void saveAll(Collection<T> entidades) {
        entidades.forEach(e -> {
            if (idDe(e) == null) atribuirId(e, proximoId++);
            registros.put(idDe(e), e);
        });
        persistir();
    }

    public synchronized Optional<T> findById(Integer id) {
        return Optional.ofNullable(registros.get(id));
    }

    public synchronized List<T> findAll() {
        return new ArrayList<>(registros.values());
    }

    public synchronized long count() {
        return registros.size();
    }

    protected synchronized List<T> filtrar(Predicate<T> condicao, Comparator<T> ordem) {
        Stream<T> s = registros.values().stream().filter(condicao);
        return (ordem == null ? s : s.sorted(ordem)).toList();
    }

    protected synchronized void persistir() {
        CsvUtil.gravar(arquivo, cabecalho(), registros.values().stream().map(this::paraLinha).toList());
    }

    protected Path diretorio() {
        return arquivo.getParent();
    }
}
