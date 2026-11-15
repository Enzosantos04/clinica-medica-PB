package br.edu.infnet.clinica.service;

import br.edu.infnet.clinica.entity.*;
import br.edu.infnet.clinica.exception.AcessoNegadoException;
import br.edu.infnet.clinica.exception.RecursoNaoEncontradoException;
import br.edu.infnet.clinica.exception.RegraNegocioException;
import br.edu.infnet.clinica.repository.ConsultaRepository;
import org.springframework.stereotype.Service;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** UC01, UC02, UC03, UC05, UC10, UC11, UC12 e conclusao do atendimento. */
@Service
public class ConsultaService {

    private final ConsultaRepository consultaRepository;
    private final AgendaService agendaService;
    private final PacienteService pacienteService;
    private final MedicoService medicoService;
    private final LembreteService lembreteService;

    public ConsultaService(ConsultaRepository consultaRepository, AgendaService agendaService,
                           PacienteService pacienteService, MedicoService medicoService,
                           LembreteService lembreteService) {
        this.consultaRepository = consultaRepository;
        this.agendaService = agendaService;
        this.pacienteService = pacienteService;
        this.medicoService = medicoService;
        this.lembreteService = lembreteService;
    }

    /** UC01 - Marcar consulta. */
    public Consulta agendar(UsuarioLogado usuario, Integer horarioId, Integer especialidadeId) {
        usuario.exigirPaciente();
        Paciente paciente = pacienteService.buscar(usuario.id());
        return criarConsulta(paciente, horarioId, especialidadeId, null);
    }

    /** UC02 - Reagendar consulta (paciente dono da consulta). */
    public Consulta reagendar(UsuarioLogado usuario, Integer consultaId, Integer novoHorarioId) {
        usuario.exigirPaciente();
        Consulta consulta = buscarDoPaciente(usuario, consultaId);
        HorarioAtendimento novoHorario = agendaService.buscarLivre(novoHorarioId);
        validarEspecialidade(novoHorario.getMedico(), consulta.getEspecialidade());
        consulta.reagendar(novoHorario);
        consultaRepository.save(consulta);
        lembreteService.reprogramar(consulta);
        return consulta;
    }

    /** UC03 - Cancelar consulta (paciente; motivo opcional). */
    public Consulta cancelarPeloPaciente(UsuarioLogado usuario, Integer consultaId, String motivo) {
        usuario.exigirPaciente();
        Consulta consulta = buscarDoPaciente(usuario, consultaId);
        consulta.cancelar(motivo == null || motivo.isBlank() ? null : motivo);
        consultaRepository.save(consulta);
        lembreteService.cancelarPendentes(consulta);
        return consulta;
    }

    /** UC11 - Cancelar consulta com motivo (regra 5: motivo obrigatorio). */
    public Consulta cancelarPeloMedico(UsuarioLogado usuario, Integer consultaId, String motivo) {
        Consulta consulta = buscarDoMedico(usuario, consultaId);
        if (motivo == null || motivo.isBlank()) {
            throw new RegraNegocioException("O motivo e obrigatorio quando o medico cancela a consulta.");
        }
        consulta.cancelar(motivo);
        consultaRepository.save(consulta);
        lembreteService.cancelarPendentes(consulta);
        return consulta;
    }

    /** Encerra o atendimento, marcando a consulta como REALIZADA. */
    public Consulta concluir(UsuarioLogado usuario, Integer consultaId) {
        Consulta consulta = buscarDoMedico(usuario, consultaId);
        consulta.concluir();
        return consultaRepository.save(consulta);
    }

    /**
     * UC10 - Agendar retorno. Pode ser feito pelo medico da consulta ou pelo paciente.
     * Regra 8: o retorno pertence ao mesmo paciente da origem (ciclos sao impossiveis
     * porque o retorno e sempre uma consulta nova).
     */
    public Consulta agendarRetorno(UsuarioLogado usuario, Integer consultaOrigemId, Integer horarioId) {
        Consulta origem = buscar(consultaOrigemId);
        verificarAcesso(usuario, origem);
        if (origem.getStatus() == StatusConsulta.CANCELADA) {
            throw new RegraNegocioException("Nao e possivel agendar retorno de consulta cancelada.");
        }
        return criarConsulta(origem.getPaciente(), horarioId, origem.getEspecialidade().getId(), origem);
    }

    /** UC05 - Consultar historico (proprio paciente). */
    public List<Consulta> historicoDoPaciente(UsuarioLogado usuario) {
        usuario.exigirPaciente();
        return consultaRepository.findByPacienteId(usuario.id());
    }

    /** UC12 - Consultar historico do paciente (regra 9: apenas pacientes sob responsabilidade do medico). */
    public List<Consulta> historicoDoPacienteParaMedico(UsuarioLogado usuario, Integer pacienteId) {
        usuario.exigirMedico();
        exigirPacienteSobResponsabilidade(usuario.id(), pacienteId);
        return consultaRepository.findByPacienteId(pacienteId);
    }

    public List<Consulta> agendaDoMedico(UsuarioLogado usuario) {
        usuario.exigirMedico();
        return consultaRepository.findByMedicoId(usuario.id());
    }

    /** Pacientes sob responsabilidade do medico: os que tem ao menos uma consulta com ele (regra 9). */
    public List<Paciente> pacientesDoMedico(UsuarioLogado usuario) {
        usuario.exigirMedico();
        Map<Integer, Paciente> pacientes = new LinkedHashMap<>();
        consultaRepository.findByMedicoId(usuario.id())
                .forEach(c -> pacientes.putIfAbsent(c.getPaciente().getId(), c.getPaciente()));
        return pacientes.values().stream().sorted(Comparator.comparing(Paciente::getNome)).toList();
    }

    public void exigirPacienteSobResponsabilidade(Integer medicoId, Integer pacienteId) {
        pacienteService.buscar(pacienteId);
        if (!consultaRepository.existsByPacienteIdAndMedicoId(pacienteId, medicoId)) {
            throw new AcessoNegadoException("Paciente nao esta sob a responsabilidade deste medico.");
        }
    }

    /** Usado pelo ProntuarioService: consulta do proprio medico (regra 6). */
    public Consulta buscarDoMedico(UsuarioLogado usuario, Integer consultaId) {
        usuario.exigirMedico();
        Consulta consulta = buscar(consultaId);
        if (!consulta.atendidaPeloMedico(usuario.id())) {
            throw new AcessoNegadoException("Apenas o medico responsavel pode alterar esta consulta.");
        }
        return consulta;
    }

    public Consulta buscar(Integer consultaId) {
        return consultaRepository.findById(consultaId)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Consulta", consultaId));
    }

    private Consulta criarConsulta(Paciente paciente, Integer horarioId, Integer especialidadeId, Consulta origem) {
        HorarioAtendimento horario = agendaService.buscarLivre(horarioId);
        Especialidade especialidade = medicoService.buscarEspecialidade(especialidadeId);
        validarEspecialidade(horario.getMedico(), especialidade);
        Consulta consulta = consultaRepository.save(new Consulta(paciente, horario, especialidade, origem));
        lembreteService.programar(consulta);
        return consulta;
    }

    /** Regra 4: a especialidade deve ser oferecida pelo medico do horario. */
    private void validarEspecialidade(Medico medico, Especialidade especialidade) {
        if (!medico.atuaEm(especialidade)) {
            throw new RegraNegocioException("O medico " + medico.getNome() + " nao atende "
                    + especialidade.getNome() + ".");
        }
    }

    private Consulta buscarDoPaciente(UsuarioLogado usuario, Integer consultaId) {
        Consulta consulta = buscar(consultaId);
        if (!consulta.pertenceAoPaciente(usuario.id())) {
            throw new AcessoNegadoException("A consulta pertence a outro paciente.");
        }
        return consulta;
    }

    private void verificarAcesso(UsuarioLogado usuario, Consulta consulta) {
        boolean permitido = usuario.perfil() == Perfil.PACIENTE
                ? consulta.pertenceAoPaciente(usuario.id())
                : consulta.atendidaPeloMedico(usuario.id());
        if (!permitido) {
            throw new AcessoNegadoException("Sem acesso a esta consulta.");
        }
    }
}
