package br.edu.infnet.clinica.entity;

import java.time.LocalDate;

public class Paciente {

    private Integer id;
    private final String nome;
    private final String email;
    private final String senhaHash;
    private String telefone;
    private final LocalDate dataNascimento;

    public Paciente(Integer id, String nome, String email, String senhaHash, String telefone, LocalDate dataNascimento) {
        this.id = id;
        this.nome = nome;
        this.email = email;
        this.senhaHash = senhaHash;
        this.telefone = telefone;
        this.dataNascimento = dataNascimento;
    }

    public void atualizarContato(String telefone) { this.telefone = telefone; }

    public Integer getId() { return id; }
    public void setId(Integer id) { this.id = id; }
    public String getNome() { return nome; }
    public String getEmail() { return email; }
    public String getSenhaHash() { return senhaHash; }
    public String getTelefone() { return telefone; }
    public LocalDate getDataNascimento() { return dataNascimento; }
}
