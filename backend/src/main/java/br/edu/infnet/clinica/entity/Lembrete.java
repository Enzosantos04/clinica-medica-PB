package br.edu.infnet.clinica.entity;

import java.time.LocalDateTime;

public class Lembrete {

    private Integer id;
    private LocalDateTime envioPrevisto;
    private LocalDateTime enviadoEm;
    private final String canal;
    private StatusLembrete status;
    private final Consulta consulta;

    public Lembrete(Integer id, Consulta consulta, LocalDateTime envioPrevisto, LocalDateTime enviadoEm,
                    String canal, StatusLembrete status) {
        this.id = id;
        this.consulta = consulta;
        this.envioPrevisto = envioPrevisto;
        this.enviadoEm = enviadoEm;
        this.canal = canal;
        this.status = status;
    }

    public Lembrete(Consulta consulta, LocalDateTime envioPrevisto, String canal) {
        this(null, consulta, envioPrevisto, null, canal, StatusLembrete.PENDENTE);
    }

    public boolean isPendente() { return status == StatusLembrete.PENDENTE; }

    public void marcarEnviado() {
        this.status = StatusLembrete.ENVIADO;
        this.enviadoEm = LocalDateTime.now();
    }

    /** Consulta cancelada: o lembrete nao deve mais ser enviado. */
    public void cancelar() { this.status = StatusLembrete.CANCELADO; }

    public void marcarFalha() { this.status = StatusLembrete.FALHOU; }

    public void reprogramar(LocalDateTime novoEnvio) {
        this.envioPrevisto = novoEnvio;
        this.status = StatusLembrete.PENDENTE;
        this.enviadoEm = null;
    }

    public Integer getId() { return id; }
    public void setId(Integer id) { this.id = id; }
    public LocalDateTime getEnvioPrevisto() { return envioPrevisto; }
    public LocalDateTime getEnviadoEm() { return enviadoEm; }
    public String getCanal() { return canal; }
    public StatusLembrete getStatus() { return status; }
    public Consulta getConsulta() { return consulta; }
}
