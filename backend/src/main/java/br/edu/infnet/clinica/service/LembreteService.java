package br.edu.infnet.clinica.service;

import br.edu.infnet.clinica.entity.Consulta;
import br.edu.infnet.clinica.entity.Lembrete;
import br.edu.infnet.clinica.entity.StatusLembrete;
import br.edu.infnet.clinica.repository.LembreteRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import java.time.LocalDateTime;
import java.util.List;

/** UC04 - Receber lembrete. */
@Service
public class LembreteService {

    private static final Logger log = LoggerFactory.getLogger(LembreteService.class);
    private static final String CANAL_PADRAO = "EMAIL";

    private final LembreteRepository lembreteRepository;
    private final long antecedenciaHoras;

    public LembreteService(LembreteRepository lembreteRepository,
                           @Value("${clinica.lembrete.antecedencia-horas:24}") long antecedenciaHoras) {
        this.lembreteRepository = lembreteRepository;
        this.antecedenciaHoras = antecedenciaHoras;
    }

    /** Programa o lembrete ao agendar uma consulta (UC01/UC10). */
    public Lembrete programar(Consulta consulta) {
        return lembreteRepository.save(new Lembrete(consulta, calcularEnvio(consulta), CANAL_PADRAO));
    }

    /** UC02: apos reagendamento, lembretes ainda nao enviados passam a valer para o novo horario. */
    public void reprogramar(Consulta consulta) {
        List<Lembrete> lembretes = lembreteRepository.findByConsultaId(consulta.getId()).stream()
                .filter(l -> l.getStatus() != StatusLembrete.ENVIADO)
                .toList();
        lembretes.forEach(l -> l.reprogramar(calcularEnvio(consulta)));
        lembreteRepository.saveAll(lembretes);
    }

    /** UC03/UC11: consulta cancelada nao gera mais aviso. */
    public void cancelarPendentes(Consulta consulta) {
        List<Lembrete> pendentes = lembreteRepository.findByConsultaId(consulta.getId()).stream()
                .filter(Lembrete::isPendente)
                .toList();
        pendentes.forEach(Lembrete::cancelar);
        lembreteRepository.saveAll(pendentes);
    }

    /** Executado a cada minuto: "envia" (registra em log) os lembretes cujo momento chegou. */
    @Scheduled(fixedDelayString = "PT1M", initialDelayString = "PT10S")
    public int enviarPendentes() {
        List<Lembrete> pendentes = lembreteRepository.findPendentesAte(LocalDateTime.now());
        for (Lembrete lembrete : pendentes) {
            try {
                Consulta c = lembrete.getConsulta();
                log.info("[{}] Lembrete para {} <{}>: consulta com {} em {}", lembrete.getCanal(),
                        c.getPaciente().getNome(), c.getPaciente().getEmail(), c.getMedico().getNome(),
                        c.getHorario().getInicio());
                lembrete.marcarEnviado();
            } catch (RuntimeException e) {
                lembrete.marcarFalha();
            }
        }
        if (!pendentes.isEmpty()) {
            lembreteRepository.saveAll(pendentes);
        }
        return pendentes.size();
    }

    public List<Lembrete> listarDoPaciente(UsuarioLogado usuario) {
        usuario.exigirPaciente();
        return lembreteRepository.findByPacienteId(usuario.id());
    }

    private LocalDateTime calcularEnvio(Consulta consulta) {
        LocalDateTime previsto = consulta.getHorario().getInicio().minusHours(antecedenciaHoras);
        LocalDateTime agora = LocalDateTime.now();
        return previsto.isBefore(agora) ? agora : previsto;
    }
}
