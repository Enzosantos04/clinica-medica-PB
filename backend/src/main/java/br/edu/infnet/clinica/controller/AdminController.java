package br.edu.infnet.clinica.controller;

import br.edu.infnet.clinica.dto.Requests.CadastroMedicoRequest;
import br.edu.infnet.clinica.dto.Requests.EspecialidadeRequest;
import br.edu.infnet.clinica.dto.Responses.EspecialidadeResponse;
import br.edu.infnet.clinica.dto.Responses.MedicoResponse;
import br.edu.infnet.clinica.service.MedicoService;
import br.edu.infnet.clinica.service.UsuarioLogado;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

/** Operacoes exclusivas do administrador. */
@RestController
@RequestMapping("/api/admin")
public class AdminController {

    private final MedicoService medicoService;

    public AdminController(MedicoService medicoService) {
        this.medicoService = medicoService;
    }

    @PostMapping("/medicos")
    @ResponseStatus(HttpStatus.CREATED)
    public MedicoResponse cadastrarMedico(UsuarioLogado usuario, @RequestBody @Valid CadastroMedicoRequest req) {
        return MedicoResponse.de(medicoService.cadastrar(usuario, req));
    }

    @PostMapping("/especialidades")
    @ResponseStatus(HttpStatus.CREATED)
    public EspecialidadeResponse cadastrarEspecialidade(UsuarioLogado usuario,
                                                        @RequestBody @Valid EspecialidadeRequest req) {
        return EspecialidadeResponse.de(medicoService.cadastrarEspecialidade(usuario, req.nome()));
    }
}
