package br.edu.infnet.clinica.entity;

import java.time.LocalDateTime;

public class HorarioAtendimento {

    private Integer id;
    private final LocalDateTime inicio;
    private final LocalDateTime fim;
    private boolean bloqueado;
    /** Medico (1) - HorarioAtendimento (0..*): disponibiliza. */
    private final Medico medico;

    public HorarioAtendimento(Integer id, Medico medico, LocalDateTime inicio, LocalDateTime fim, boolean bloqueado) {
        if (inicio == null || fim == null || !inicio.isBefore(fim)) {
            throw new IllegalArgumentException("O inicio do horario deve ser anterior ao fim.");
        }
        this.id = id;
        this.medico = medico;
        this.inicio = inicio;
        this.fim = fim;
        this.bloqueado = bloqueado;
    }

    public boolean sobrepoe(LocalDateTime outroInicio, LocalDateTime outroFim) {
        return inicio.isBefore(outroFim) && outroInicio.isBefore(fim);
    }

    public void bloquear() { this.bloqueado = true; }
    public void desbloquear() { this.bloqueado = false; }

    public Integer getId() { return id; }
    public void setId(Integer id) { this.id = id; }
    public LocalDateTime getInicio() { return inicio; }
    public LocalDateTime getFim() { return fim; }
    public boolean isBloqueado() { return bloqueado; }
    public Medico getMedico() { return medico; }
}
