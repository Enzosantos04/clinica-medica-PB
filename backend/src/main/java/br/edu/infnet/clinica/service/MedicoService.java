package br.edu.infnet.clinica.service;

import br.edu.infnet.clinica.dto.Requests.CadastroMedicoRequest;
import br.edu.infnet.clinica.entity.Especialidade;
import br.edu.infnet.clinica.entity.Medico;
import br.edu.infnet.clinica.exception.RecursoNaoEncontradoException;
import br.edu.infnet.clinica.exception.RegraNegocioException;
import br.edu.infnet.clinica.repository.EspecialidadeRepository;
import br.edu.infnet.clinica.repository.MedicoRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import java.util.LinkedHashSet;
import java.util.List;

@Service
public class MedicoService {

    private final MedicoRepository medicoRepository;
    private final EspecialidadeRepository especialidadeRepository;
    private final AuthService authService;
    private final PasswordEncoder passwordEncoder;

    public MedicoService(MedicoRepository medicoRepository, EspecialidadeRepository especialidadeRepository,
                         AuthService authService, PasswordEncoder passwordEncoder) {
        this.medicoRepository = medicoRepository;
        this.especialidadeRepository = especialidadeRepository;
        this.authService = authService;
        this.passwordEncoder = passwordEncoder;
    }

    /**
     * Cadastro de medico, exclusivo do administrador. Regras: e-mail unico entre todos os
     * usuarios, CRM unico por UF e ao menos uma especialidade existente (Medico 0..* - 1..* Especialidade).
     */
    public Medico cadastrar(UsuarioLogado usuario, CadastroMedicoRequest dados) {
        usuario.exigirAdmin();
        if (authService.emailEmUso(dados.email())) {
            throw new RegraNegocioException("Ja existe um usuario com este e-mail.");
        }
        String uf = dados.ufCrm().toUpperCase();
        if (medicoRepository.existsByCrm(dados.crm(), uf)) {
            throw new RegraNegocioException("Ja existe medico com o CRM " + dados.crm() + "/" + uf + ".");
        }
        if (dados.especialidadeIds() == null || dados.especialidadeIds().isEmpty()) {
            throw new RegraNegocioException("O medico deve atuar em pelo menos uma especialidade.");
        }
        Medico medico = new Medico(null, dados.nome(), dados.email(), passwordEncoder.encode(dados.senha()),
                dados.crm(), uf);
        new LinkedHashSet<>(dados.especialidadeIds()).forEach(id -> medico.adicionarEspecialidade(buscarEspecialidade(id)));
        return medicoRepository.save(medico);
    }

    /** Cadastro de especialidade, exclusivo do administrador. */
    public Especialidade cadastrarEspecialidade(UsuarioLogado usuario, String nome) {
        usuario.exigirAdmin();
        if (especialidadeRepository.existsByNome(nome)) {
            throw new RegraNegocioException("Especialidade ja cadastrada.");
        }
        return especialidadeRepository.save(new Especialidade(null, nome.trim()));
    }

    public List<Especialidade> listarEspecialidades() {
        return especialidadeRepository.findAll();
    }

    public Especialidade buscarEspecialidade(Integer id) {
        return especialidadeRepository.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Especialidade", id));
    }

    public List<Medico> listarPorEspecialidade(Integer especialidadeId) {
        if (especialidadeId == null) {
            return medicoRepository.findAll();
        }
        buscarEspecialidade(especialidadeId);
        return medicoRepository.findByEspecialidadeId(especialidadeId);
    }

    public Medico buscar(Integer id) {
        return medicoRepository.findById(id).orElseThrow(() -> new RecursoNaoEncontradoException("Medico", id));
    }
}
