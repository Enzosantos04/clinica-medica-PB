package br.edu.infnet.clinica.entity;

import java.time.LocalDateTime;

public class SolicitacaoExame {

    private Integer id;
    private final LocalDateTime solicitadaEm;
    private final String nomeExame;
    private final String orientacoes;
    private final Consulta consulta;

    public SolicitacaoExame(Integer id, Consulta consulta, LocalDateTime solicitadaEm, String nomeExame,
                            String orientacoes) {
        this.id = id;
        this.consulta = consulta;
        this.solicitadaEm = solicitadaEm;
        this.nomeExame = nomeExame;
        this.orientacoes = orientacoes;
    }

    public SolicitacaoExame(Consulta consulta, String nomeExame, String orientacoes) {
        this(null, consulta, LocalDateTime.now(), nomeExame, orientacoes);
    }

    public Integer getId() { return id; }
    public void setId(Integer id) { this.id = id; }
    public LocalDateTime getSolicitadaEm() { return solicitadaEm; }
    public String getNomeExame() { return nomeExame; }
    public String getOrientacoes() { return orientacoes; }
    public Consulta getConsulta() { return consulta; }
}
