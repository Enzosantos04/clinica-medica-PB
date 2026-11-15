package br.edu.infnet.clinica.config;

import br.edu.infnet.clinica.entity.*;
import br.edu.infnet.clinica.repository.*;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

/**
 * Popula os CSVs na primeira execucao (quando ainda nao ha especialidades).
 * Usuarios de teste (senha 123456): admin@clinica.com (administrador), ana@clinica.com / carlos@clinica.com (medicos),
 * maria@email.com / joao@email.com (pacientes).
 */
@Component
public class DadosIniciais implements CommandLineRunner {

    private final EspecialidadeRepository especialidadeRepository;
    private final MedicoRepository medicoRepository;
    private final PacienteRepository pacienteRepository;
    private final HorarioAtendimentoRepository horarioRepository;
    private final AdministradorRepository administradorRepository;
    private final PasswordEncoder encoder;

    public DadosIniciais(EspecialidadeRepository especialidadeRepository, MedicoRepository medicoRepository,
                         PacienteRepository pacienteRepository, HorarioAtendimentoRepository horarioRepository,
                         AdministradorRepository administradorRepository, PasswordEncoder encoder) {
        this.administradorRepository = administradorRepository;
        this.especialidadeRepository = especialidadeRepository;
        this.medicoRepository = medicoRepository;
        this.pacienteRepository = pacienteRepository;
        this.horarioRepository = horarioRepository;
        this.encoder = encoder;
    }

    @Override
    public void run(String... args) {
        // Sempre garante um administrador (inclusive em pastas de dados criadas antes deste perfil existir)
        if (administradorRepository.count() == 0) {
            administradorRepository.save(new Administrador(null, "Administrador", "admin@clinica.com",
                    encoder.encode("123456")));
        }
        if (especialidadeRepository.count() > 0) {
            return;
        }
        Especialidade clinica = especialidadeRepository.save(new Especialidade(null, "Clinica Geral"));
        Especialidade cardio = especialidadeRepository.save(new Especialidade(null, "Cardiologia"));
        Especialidade derma = especialidadeRepository.save(new Especialidade(null, "Dermatologia"));

        String senha = encoder.encode("123456");
        Medico ana = new Medico(null, "Dra. Ana Souza", "ana@clinica.com", senha, "123456", "RJ");
        ana.adicionarEspecialidade(clinica);
        ana.adicionarEspecialidade(cardio);
        medicoRepository.save(ana);
        Medico carlos = new Medico(null, "Dr. Carlos Lima", "carlos@clinica.com", senha, "654321", "RJ");
        carlos.adicionarEspecialidade(derma);
        medicoRepository.save(carlos);

        pacienteRepository.save(new Paciente(null, "Maria Oliveira", "maria@email.com", senha, "21999990000",
                LocalDate.of(1990, 5, 10)));
        pacienteRepository.save(new Paciente(null, "Joao Pereira", "joao@email.com", senha, "21988880000",
                LocalDate.of(1985, 8, 22)));

        // Horarios de 30 min nos proximos 5 dias, das 9h as 11h
        for (int dia = 1; dia <= 5; dia++) {
            for (int slot = 0; slot < 4; slot++) {
                LocalDateTime inicio = LocalDateTime.of(LocalDate.now().plusDays(dia), LocalTime.of(9, 0))
                        .plusMinutes(30L * slot);
                horarioRepository.save(new HorarioAtendimento(null, ana, inicio, inicio.plusMinutes(30), false));
                horarioRepository.save(new HorarioAtendimento(null, carlos, inicio, inicio.plusMinutes(30), false));
            }
        }
    }
}
