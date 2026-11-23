package br.edu.infnet.clinica.service;

import br.edu.infnet.clinica.dto.Responses.SessaoResponse;
import br.edu.infnet.clinica.entity.Perfil;
import br.edu.infnet.clinica.exception.RegraNegocioException;
import br.edu.infnet.clinica.repository.AdministradorRepository;
import br.edu.infnet.clinica.repository.MedicoRepository;
import br.edu.infnet.clinica.repository.PacienteRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

/** Autenticacao propria: compara a senha com o senhaHash (BCrypt) e emite um token assinado (TokenService). */
@Service
public class AuthService {

    private final PacienteRepository pacienteRepository;
    private final MedicoRepository medicoRepository;
    private final AdministradorRepository administradorRepository;
    private final PasswordEncoder passwordEncoder;
    private final TokenService tokenService;

    public AuthService(PacienteRepository pacienteRepository, MedicoRepository medicoRepository,
                       AdministradorRepository administradorRepository, PasswordEncoder passwordEncoder,
                       TokenService tokenService) {
        this.tokenService = tokenService;
        this.pacienteRepository = pacienteRepository;
        this.medicoRepository = medicoRepository;
        this.administradorRepository = administradorRepository;
        this.passwordEncoder = passwordEncoder;
    }

    /** O e-mail identifica o usuario no login, por isso e unico entre pacientes, medicos e administradores. */
    public boolean emailEmUso(String email) {
        return pacienteRepository.existsByEmail(email) || medicoRepository.findByEmail(email).isPresent()
                || administradorRepository.findByEmail(email).isPresent();
    }

    public SessaoResponse login(String email, String senha) {
        var paciente = pacienteRepository.findByEmail(email);
        if (paciente.isPresent() && passwordEncoder.matches(senha, paciente.get().getSenhaHash())) {
            return sessao(paciente.get().getId(), Perfil.PACIENTE, paciente.get().getNome());
        }
        var medico = medicoRepository.findByEmail(email);
        if (medico.isPresent() && passwordEncoder.matches(senha, medico.get().getSenhaHash())) {
            return sessao(medico.get().getId(), Perfil.MEDICO, medico.get().getNome());
        }
        var admin = administradorRepository.findByEmail(email);
        if (admin.isPresent() && passwordEncoder.matches(senha, admin.get().getSenhaHash())) {
            return sessao(admin.get().getId(), Perfil.ADMIN, admin.get().getNome());
        }
        throw new RegraNegocioException("E-mail ou senha invalidos.");
    }

    private SessaoResponse sessao(Integer id, Perfil perfil, String nome) {
        return new SessaoResponse(id, perfil, nome, tokenService.emitir(id, perfil));
    }
}
