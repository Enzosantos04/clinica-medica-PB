package br.edu.infnet.clinica.service;

import br.edu.infnet.clinica.dto.Requests.CadastroPacienteRequest;
import br.edu.infnet.clinica.entity.Paciente;
import br.edu.infnet.clinica.exception.RecursoNaoEncontradoException;
import br.edu.infnet.clinica.exception.RegraNegocioException;
import br.edu.infnet.clinica.repository.PacienteRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class PacienteService {

    private final PacienteRepository pacienteRepository;
    private final AuthService authService;
    private final PasswordEncoder passwordEncoder;

    public PacienteService(PacienteRepository pacienteRepository, AuthService authService,
                           PasswordEncoder passwordEncoder) {
        this.pacienteRepository = pacienteRepository;
        this.authService = authService;
        this.passwordEncoder = passwordEncoder;
    }

    public Paciente cadastrar(CadastroPacienteRequest dados) {
        if (authService.emailEmUso(dados.email())) {
            throw new RegraNegocioException("Ja existe um usuario com este e-mail.");
        }
        Paciente paciente = new Paciente(null, dados.nome(), dados.email(), passwordEncoder.encode(dados.senha()),
                dados.telefone(), dados.dataNascimento());
        return pacienteRepository.save(paciente);
    }

    public Paciente buscar(Integer id) {
        return pacienteRepository.findById(id).orElseThrow(() -> new RecursoNaoEncontradoException("Paciente", id));
    }
}
