package br.edu.infnet.clinica.service;

import br.edu.infnet.clinica.entity.HorarioAtendimento;
import br.edu.infnet.clinica.entity.Medico;
import br.edu.infnet.clinica.exception.AcessoNegadoException;
import br.edu.infnet.clinica.exception.RecursoNaoEncontradoException;
import br.edu.infnet.clinica.exception.RegraNegocioException;
import br.edu.infnet.clinica.repository.ConsultaRepository;
import br.edu.infnet.clinica.repository.HorarioAtendimentoRepository;
import org.springframework.stereotype.Service;
import java.time.LocalDateTime;
import java.util.List;

/** Gerencia os HorarioAtendimento (a "agenda" do medico). */
@Service
public class AgendaService {

    private final HorarioAtendimentoRepository horarioRepository;
    private final ConsultaRepository consultaRepository;
    private final MedicoService medicoService;

    public AgendaService(HorarioAtendimentoRepository horarioRepository, ConsultaRepository consultaRepository,
                         MedicoService medicoService) {
        this.horarioRepository = horarioRepository;
        this.consultaRepository = consultaRepository;
        this.medicoService = medicoService;
    }

    /** Regra 2: inicio anterior ao fim e sem sobreposicao com outros horarios do mesmo medico. */
    public HorarioAtendimento criarHorario(UsuarioLogado usuario, LocalDateTime inicio, LocalDateTime fim) {
        usuario.exigirMedico();
        if (inicio.isBefore(LocalDateTime.now())) {
            throw new RegraNegocioException("Nao e possivel abrir horario no passado.");
        }
        Medico medico = medicoService.buscar(usuario.id());
        boolean sobrepoe = horarioRepository.findByMedicoId(medico.getId()).stream()
                .anyMatch(h -> h.sobrepoe(inicio, fim));
        if (sobrepoe) {
            throw new RegraNegocioException("O horario se sobrepoe a outro horario do medico.");
        }
        return horarioRepository.save(new HorarioAtendimento(null, medico, inicio, fim, false));
    }

    public HorarioAtendimento bloquear(UsuarioLogado usuario, Integer horarioId) {
        HorarioAtendimento horario = buscarDoMedico(usuario, horarioId);
        if (consultaRepository.existsAtivaNoHorario(horarioId)) {
            throw new RegraNegocioException("Horario possui consulta ativa; cancele-a antes de bloquear.");
        }
        horario.bloquear();
        return horarioRepository.save(horario);
    }

    public HorarioAtendimento desbloquear(UsuarioLogado usuario, Integer horarioId) {
        HorarioAtendimento horario = buscarDoMedico(usuario, horarioId);
        horario.desbloquear();
        return horarioRepository.save(horario);
    }

    public List<HorarioAtendimento> listarDisponiveis(Integer medicoId) {
        medicoService.buscar(medicoId);
        LocalDateTime agora = LocalDateTime.now();
        return horarioRepository.findByMedicoId(medicoId).stream()
                .filter(h -> !h.isBloqueado() && h.getInicio().isAfter(agora))
                .filter(h -> !consultaRepository.existsAtivaNoHorario(h.getId()))
                .toList();
    }

    public List<HorarioAtendimento> listarDoMedico(UsuarioLogado usuario) {
        usuario.exigirMedico();
        return horarioRepository.findByMedicoId(usuario.id());
    }

    /**
     * Garante que o horario pode receber uma consulta: existe, e futuro, nao bloqueado
     * e nao possui outra consulta ativa (regra 3).
     */
    public HorarioAtendimento buscarLivre(Integer horarioId) {
        HorarioAtendimento horario = buscar(horarioId);
        if (horario.isBloqueado()) {
            throw new RegraNegocioException("Horario bloqueado para agendamento.");
        }
        if (!horario.getInicio().isAfter(LocalDateTime.now())) {
            throw new RegraNegocioException("Horario ja passou.");
        }
        if (consultaRepository.existsAtivaNoHorario(horarioId)) {
            throw new RegraNegocioException("Horario ja ocupado por outra consulta.");
        }
        return horario;
    }

    public HorarioAtendimento buscar(Integer horarioId) {
        return horarioRepository.findById(horarioId)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Horario", horarioId));
    }

    private HorarioAtendimento buscarDoMedico(UsuarioLogado usuario, Integer horarioId) {
        usuario.exigirMedico();
        HorarioAtendimento horario = buscar(horarioId);
        if (!horario.getMedico().getId().equals(usuario.id())) {
            throw new AcessoNegadoException("O horario pertence a outro medico.");
        }
        return horario;
    }
}
