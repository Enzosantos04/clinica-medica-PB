package br.edu.infnet.clinica.entity;

import java.time.LocalDateTime;

public class AnotacaoMedica {

    private Integer id;
    private final LocalDateTime registradaEm;
    private final String conteudo;
    private final Consulta consulta;

    public AnotacaoMedica(Integer id, Consulta consulta, LocalDateTime registradaEm, String conteudo) {
        this.id = id;
        this.consulta = consulta;
        this.registradaEm = registradaEm;
        this.conteudo = conteudo;
    }

    public AnotacaoMedica(Consulta consulta, String conteudo) {
        this(null, consulta, LocalDateTime.now(), conteudo);
    }

    public Integer getId() { return id; }
    public void setId(Integer id) { this.id = id; }
    public LocalDateTime getRegistradaEm() { return registradaEm; }
    public String getConteudo() { return conteudo; }
    public Consulta getConsulta() { return consulta; }
}
