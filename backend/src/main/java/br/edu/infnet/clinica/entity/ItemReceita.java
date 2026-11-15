package br.edu.infnet.clinica.entity;

public class ItemReceita {

    private Integer id;
    private final String medicamento;
    private final String dose;
    private final String viaAdministracao;
    private final String frequencia;
    private final String duracao;
    private final String orientacoes;

    public ItemReceita(Integer id, String medicamento, String dose, String viaAdministracao,
                       String frequencia, String duracao, String orientacoes) {
        this.id = id;
        this.medicamento = medicamento;
        this.dose = dose;
        this.viaAdministracao = viaAdministracao;
        this.frequencia = frequencia;
        this.duracao = duracao;
        this.orientacoes = orientacoes;
    }

    public Integer getId() { return id; }
    public void setId(Integer id) { this.id = id; }
    public String getMedicamento() { return medicamento; }
    public String getDose() { return dose; }
    public String getViaAdministracao() { return viaAdministracao; }
    public String getFrequencia() { return frequencia; }
    public String getDuracao() { return duracao; }
    public String getOrientacoes() { return orientacoes; }
}
