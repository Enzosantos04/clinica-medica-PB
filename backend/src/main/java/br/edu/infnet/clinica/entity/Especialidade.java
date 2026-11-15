package br.edu.infnet.clinica.entity;

public class Especialidade {

    private Integer id;
    private final String nome;

    public Especialidade(Integer id, String nome) {
        this.id = id;
        this.nome = nome;
    }

    public Integer getId() { return id; }
    public void setId(Integer id) { this.id = id; }
    public String getNome() { return nome; }
}
