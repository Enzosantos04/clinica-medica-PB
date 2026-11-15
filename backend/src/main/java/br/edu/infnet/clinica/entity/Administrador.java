package br.edu.infnet.clinica.entity;

/** Usuario responsavel pelo cadastro de medicos e especialidades. */
public class Administrador {

    private Integer id;
    private final String nome;
    private final String email;
    private final String senhaHash;

    public Administrador(Integer id, String nome, String email, String senhaHash) {
        this.id = id;
        this.nome = nome;
        this.email = email;
        this.senhaHash = senhaHash;
    }

    public Integer getId() { return id; }
    public void setId(Integer id) { this.id = id; }
    public String getNome() { return nome; }
    public String getEmail() { return email; }
    public String getSenhaHash() { return senhaHash; }
}
