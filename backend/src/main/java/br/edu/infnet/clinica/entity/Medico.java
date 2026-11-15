package br.edu.infnet.clinica.entity;

import java.util.LinkedHashSet;
import java.util.Set;

public class Medico {

    private Integer id;
    private final String nome;
    private final String email;
    private final String senhaHash;
    private final String crm;
    private final String ufCrm;
    /** Medico (0..*) - Especialidade (1..*): atua em. */
    private final Set<Especialidade> especialidades = new LinkedHashSet<>();

    public Medico(Integer id, String nome, String email, String senhaHash, String crm, String ufCrm) {
        this.id = id;
        this.nome = nome;
        this.email = email;
        this.senhaHash = senhaHash;
        this.crm = crm;
        this.ufCrm = ufCrm;
    }

    public void adicionarEspecialidade(Especialidade especialidade) {
        especialidades.add(especialidade);
    }

    public boolean atuaEm(Especialidade especialidade) {
        return especialidades.stream().anyMatch(e -> e.getId().equals(especialidade.getId()));
    }

    public Integer getId() { return id; }
    public void setId(Integer id) { this.id = id; }
    public String getNome() { return nome; }
    public String getEmail() { return email; }
    public String getSenhaHash() { return senhaHash; }
    public String getCrm() { return crm; }
    public String getUfCrm() { return ufCrm; }
    public Set<Especialidade> getEspecialidades() { return especialidades; }
}
