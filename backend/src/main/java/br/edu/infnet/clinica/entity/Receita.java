package br.edu.infnet.clinica.entity;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class Receita {

    private Integer id;
    private final LocalDateTime emitidaEm;
    private final String observacoes;
    private final Consulta consulta;
    /** Receita (1) - ItemReceita (1..*): contem (composicao). */
    private final List<ItemReceita> itens = new ArrayList<>();

    public Receita(Integer id, Consulta consulta, LocalDateTime emitidaEm, String observacoes) {
        this.id = id;
        this.consulta = consulta;
        this.emitidaEm = emitidaEm;
        this.observacoes = observacoes;
    }

    public Receita(Consulta consulta, String observacoes) {
        this(null, consulta, LocalDateTime.now(), observacoes);
    }

    public void adicionarItem(ItemReceita item) {
        itens.add(item);
    }

    public boolean possuiItens() { return !itens.isEmpty(); }

    public Integer getId() { return id; }
    public void setId(Integer id) { this.id = id; }
    public LocalDateTime getEmitidaEm() { return emitidaEm; }
    public String getObservacoes() { return observacoes; }
    public Consulta getConsulta() { return consulta; }
    public List<ItemReceita> getItens() { return Collections.unmodifiableList(itens); }
}
