package br.edu.infnet.clinica.entity;

import java.time.LocalDateTime;

/**
 * Agendamento entre paciente e medico. Anotacoes, exames, receitas e lembretes
 * referenciam a consulta pelo id e sao obtidos pelos respectivos repositorios.
 */
public class Consulta {

    private Integer id;
    private final LocalDateTime criadaEm;
    private StatusConsulta status;
    private String motivoCancelamento;
    private final Paciente paciente;
    private HorarioAtendimento horario;
    private final Especialidade especialidade;
    /** Consulta (0..1) - Consulta (0..*): origina retornos. */
    private final Consulta consultaOrigem;

    /** Nova consulta (UC01 / UC10). */
    public Consulta(Paciente paciente, HorarioAtendimento horario, Especialidade especialidade, Consulta consultaOrigem) {
        this(null, LocalDateTime.now(), StatusConsulta.AGENDADA, null, paciente, horario, especialidade, consultaOrigem);
    }

    /** Reconstrucao a partir da persistencia. */
    public Consulta(Integer id, LocalDateTime criadaEm, StatusConsulta status, String motivoCancelamento,
                    Paciente paciente, HorarioAtendimento horario, Especialidade especialidade,
                    Consulta consultaOrigem) {
        this.id = id;
        this.criadaEm = criadaEm;
        this.status = status;
        this.motivoCancelamento = motivoCancelamento;
        this.paciente = paciente;
        this.horario = horario;
        this.especialidade = especialidade;
        this.consultaOrigem = consultaOrigem;
    }

    /** Troca o horario da consulta (regra 3: sem auditoria das datas antigas). */
    public void reagendar(HorarioAtendimento novoHorario) {
        exigirAgendada("reagendar");
        this.horario = novoHorario;
    }

    public void cancelar(String motivo) {
        exigirAgendada("cancelar");
        this.status = StatusConsulta.CANCELADA;
        this.motivoCancelamento = motivo;
    }

    public void concluir() {
        exigirAgendada("concluir");
        this.status = StatusConsulta.REALIZADA;
    }

    public boolean isAtiva() { return status != StatusConsulta.CANCELADA; }

    /** O medico e derivado do horario. */
    public Medico getMedico() { return horario.getMedico(); }

    public boolean pertenceAoPaciente(Integer pacienteId) { return paciente.getId().equals(pacienteId); }

    public boolean atendidaPeloMedico(Integer medicoId) { return getMedico().getId().equals(medicoId); }

    private void exigirAgendada(String acao) {
        if (status != StatusConsulta.AGENDADA) {
            throw new IllegalStateException("Nao e possivel " + acao + " uma consulta com status " + status + ".");
        }
    }

    public Integer getId() { return id; }
    public void setId(Integer id) { this.id = id; }
    public LocalDateTime getCriadaEm() { return criadaEm; }
    public StatusConsulta getStatus() { return status; }
    public String getMotivoCancelamento() { return motivoCancelamento; }
    public Paciente getPaciente() { return paciente; }
    public HorarioAtendimento getHorario() { return horario; }
    public Especialidade getEspecialidade() { return especialidade; }
    public Consulta getConsultaOrigem() { return consultaOrigem; }
}
